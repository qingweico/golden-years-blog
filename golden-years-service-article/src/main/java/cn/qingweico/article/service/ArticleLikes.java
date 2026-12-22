package cn.qingweico.article.service;

import cn.qingweico.article.inbox.InboxService;
import cn.qingweico.article.mapper.ArticleMapper;
import cn.qingweico.global.RedisConst;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
public class ArticleLikes {
    private static final DefaultRedisScript<Long> CHANGE = new DefaultRedisScript<>(
            "local previous = redis.call('EXISTS', KEYS[1]); "
                    + "if ARGV[1] == '1' and previous == 0 then "
                    + "redis.call('INCR', KEYS[2]); redis.call('SET', KEYS[1], 'true'); "
                    + "elseif ARGV[1] == '0' and previous == 1 then "
                    + "local count = tonumber(redis.call('GET', KEYS[2]) or '0'); "
                    + "if count > 0 then redis.call('DECR', KEYS[2]); end; redis.call('DEL', KEYS[1]); end; return 1",
            Long.class);

    private final ArticleMapper articles;
    private final StringRedisTemplate redis;
    private final InboxService inbox;

    public ArticleLikes(ArticleMapper articles, StringRedisTemplate redis, InboxService inbox) {
        this.articles = articles;
        this.redis = redis;
        this.inbox = inbox;
    }

    @Transactional
    public boolean setLike(String article, String actor, boolean liked) {
        String owner = articles.lockPublicArticleOwner(article);
        if (owner == null) {
            return false;
        }
        if (liked) {
            inbox.articleLiked(owner, actor, article);
        }
        redis.execute(CHANGE, Arrays.asList(RedisConst.REDIS_ARTICLE_ALREADY_STAR + ":" + article + "-" + actor,
                RedisConst.REDIS_ARTICLE_STAR_COUNTS + ":" + article), liked ? "1" : "0");
        return true;
    }
}
