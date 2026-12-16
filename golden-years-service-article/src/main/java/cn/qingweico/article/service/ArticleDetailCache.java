package cn.qingweico.article.service;

import cn.qingweico.entity.model.ArticleDetail;
import cn.qingweico.global.RedisConst;
import cn.qingweico.util.JsonUtils;
import cn.qingweico.util.RedisCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
public class ArticleDetailCache {

    private static final Duration DETAIL_TTL = Duration.ofMinutes(10);
    private static final String LOADING_PREFIX = "loading:";

    // A missing or legacy (persistent) key gives one reader permission to fill it.
    private static final RedisScript<String> READ_OR_RESERVE = RedisScript.of("""
            if redis.call('TTL', KEYS[1]) >= 0 then
                return redis.call('GET', KEYS[1])
            end
            redis.call('SET', KEYS[1], ARGV[1], 'EX', 10)
            return nil
            """, String.class);

    // Eviction also removes the reservation, so an older reader cannot undo an edit.
    private static final RedisScript<Long> FINISH_LOAD = RedisScript.of("""
            if redis.call('GET', KEYS[1]) ~= ARGV[1] then
                return 0
            end
            if ARGV[2] == '' then
                return redis.call('DEL', KEYS[1])
            end
            redis.call('SET', KEYS[1], ARGV[2], 'EX', ARGV[3])
            return 1
            """, Long.class);

    private final RedisCache redis;

    public ArticleDetailCache(RedisCache redis) {
        this.redis = redis;
    }

    public ArticleDetail get(String articleId, Supplier<ArticleDetail> loadFromDatabase) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            return loadFromDatabase.get();
        }
        List<String> keys = Collections.singletonList(key(articleId));
        String reservation = LOADING_PREFIX + UUID.randomUUID();
        String value;
        try {
            value = redis.execute(READ_OR_RESERVE, keys, reservation);
        } catch (DataAccessException e) {
            log.warn("Article detail cache read failed for {}", articleId, e);
            return loadFromDatabase.get();
        }
        if (value != null) {
            if (!value.startsWith(LOADING_PREFIX)) {
                ArticleDetail cached = JsonUtils.jsonToPojo(value, ArticleDetail.class);
                if (cached != null && cached.getCreateTime() != null) {
                    return cached;
                }
            }
            return loadFromDatabase.get();
        }
        ArticleDetail fresh = loadFromDatabase.get();
        String json = fresh != null && fresh.getCreateTime() != null ? JsonUtils.objectToJson(fresh) : null;
        try {
            redis.execute(FINISH_LOAD, keys, reservation, StringUtils.defaultString(json),
                    Long.toString(DETAIL_TTL.getSeconds()));
        } catch (DataAccessException e) {
            log.warn("Article detail cache write failed for {}", articleId, e);
        }
        return fresh;
    }

    public void invalidateAfterCommit(String articleId) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    invalidate(articleId);
                }
            });
        } else {
            invalidate(articleId);
        }
    }

    private void invalidate(String articleId) {
        try {
            redis.del(key(articleId));
        } catch (DataAccessException e) {
            log.warn("Article detail cache eviction failed for {}", articleId, e);
        }
    }

    private static String key(String articleId) {
        return RedisConst.REDIS_ARTICLE_DETAIL + ":" + articleId;
    }
}
