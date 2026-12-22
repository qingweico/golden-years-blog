package cn.qingweico.article.config;

import org.redisson.Redisson;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.StringUtils;

/**
 * @author zqw
 * @date 2026/12/18
 */
@Configuration
public class ArticlePublishRedisConfig {

    public record Queues(RBlockingQueue<String> ready, RDelayedQueue<String> delayed) {
    }

    @Bean
    @Lazy
    public Queues articlePublishQueues(RedissonClient client) {
        RBlockingQueue<String> ready = client.getBlockingQueue("golden-years:article:publish", StringCodec.INSTANCE);
        // 每个实例注册一次, 重启后也会继续转发 Redis 中已存在的延迟任务
        return new Queues(ready, client.getDelayedQueue(ready));
    }

    @Bean(destroyMethod = "shutdown")
    @Lazy
    public RedissonClient articlePublishRedis(RedisProperties redis) {
        Config config = new Config();
        String scheme = redis.isSsl() ? "rediss://" : "redis://";
        SingleServerConfig server = config.useSingleServer()
                .setAddress(scheme + redis.getHost() + ":" + redis.getPort())
                .setDatabase(redis.getDatabase());
        if (StringUtils.hasText(redis.getUsername())) {
            server.setUsername(redis.getUsername());
        }
        if (StringUtils.hasText(redis.getPassword())) {
            server.setPassword(redis.getPassword());
        }
        return Redisson.create(config);
    }
}
