package cn.qingweico.article.service;

import cn.qingweico.article.mapper.CommentsMapper;
import cn.qingweico.article.inbox.InboxService;
import cn.qingweico.entity.Comments;
import cn.qingweico.entity.model.CommentsTree;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class CommentLikes {
    private static final String DIRTY = "{comment-likes}:dirty";
    private static final String COUNT = "count";
    private static final String REVISION = "revision";
    private static final String USER_PREFIX = "user:";
    private static final DefaultRedisScript<Long> CHANGE = new DefaultRedisScript<>(
            "redis.call('HINCRBY', KEYS[1], 'count', ARGV[1]); "
                    + "redis.call('HSET', KEYS[1], ARGV[2], ARGV[3]); "
                    + "redis.call('HSET', KEYS[1], 'revision', ARGV[5]); "
                    + "return redis.call('SADD', KEYS[2], ARGV[4])", Long.class);
    private static final DefaultRedisScript<Long> CLEAN = new DefaultRedisScript<>(
            "if redis.call('HGET', KEYS[1], 'revision') ~= ARGV[1] then return 0 end; "
                    + "redis.call('DEL', KEYS[1]); "
                    + "if ARGV[3] ~= '' then redis.call('HSET', KEYS[1], 'count', ARGV[3]) end; "
                    + "return redis.call('SREM', KEYS[2], ARGV[2])", Long.class);

    @Resource
    private StringRedisTemplate redis;
    @Resource
    private CommentsMapper commentsMapper;
    @Resource
    private TransactionTemplate transactions;
    @Resource
    private InboxService inbox;

    public void populate(CommentsTree comment, String viewerId) {
        String id = comment.getCommentId();
        comment.setLikes(readCount(id));
        if (viewerId != null) {
            String pending = hashes().get(key(id), USER_PREFIX + viewerId);
            if (pending != null) {
                comment.setLiked(Boolean.parseBoolean(pending));
            }
        }
    }

    public boolean setLike(String id, String userId, boolean liked) {
        return Boolean.TRUE.equals(transactions.execute(status -> {
            Comments comment = commentsMapper.lockPublicComment(id);
            if (comment == null) {
                return false;
            }
            String userField = USER_PREFIX + userId;
            String pending = hashes().get(key(id), userField);
            boolean previous = pending == null
                    ? commentsMapper.hasLike(id, userId) : Boolean.parseBoolean(pending);
            if (liked) {
                inbox.commentLiked(comment.getUserId(), userId, comment.getArticleId(), id, comment.getContent());
            }
            if (previous != liked) {
                readCount(id);
                redis.execute(CHANGE, Arrays.asList(key(id), DIRTY),
                        liked ? "1" : "-1", userField, Boolean.toString(liked), id, UUID.randomUUID().toString());
            }
            return true;
        }));
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Shanghai")
    public void flush() {
        Set<String> ids = redis.opsForSet().members(DIRTY);
        for (String id : ids == null ? Collections.<String>emptySet() : ids) {
            try {
                flushComment(id);
            } catch (RuntimeException e) {
                log.error("Failed to persist comment likes for {}", id, e);
            }
        }
    }

    private void flushComment(String id) {
        Map<String, String> snapshot = transactions.execute(status -> {
            boolean exists = commentsMapper.lockComment(id) != null;
            Map<String, String> values = hashes().entries(key(id));
            if (exists && values.containsKey(REVISION)) {
                values.forEach((field, value) -> {
                    if (field.startsWith(USER_PREFIX)) {
                        String userId = field.substring(USER_PREFIX.length());
                        boolean liked = Boolean.parseBoolean(value);
                        if (liked && !commentsMapper.hasLike(id, userId)) {
                            commentsMapper.insertLike(id, userId);
                        } else if (!liked) {
                            commentsMapper.deleteLike(id, userId);
                        }
                    }
                });
                commentsMapper.saveLikes(id, Integer.parseInt(values.get(COUNT)));
            } else if (!exists) {
                values.remove(COUNT);
            }
            return values;
        });
        if (snapshot != null && snapshot.containsKey(REVISION)) {
            redis.execute(CLEAN, Arrays.asList(key(id), DIRTY),
                    snapshot.get(REVISION), id, snapshot.getOrDefault(COUNT, ""));
        }
    }

    private int readCount(String id) {
        String key = key(id);
        String cached = hashes().get(key, COUNT);
        if (cached != null) {
            return Integer.parseInt(cached);
        }
        Integer stored = commentsMapper.readLikes(id);
        if (stored == null) {
            return 0;
        }
        if (!hashes().putIfAbsent(key, COUNT, stored.toString())) {
            String populated = hashes().get(key, COUNT);
            if (populated != null) {
                return Integer.parseInt(populated);
            }
        }
        return stored;
    }

    private HashOperations<String, String, String> hashes() {
        return redis.opsForHash();
    }

    private String key(String id) {
        return "{comment-likes}:" + id;
    }
}
