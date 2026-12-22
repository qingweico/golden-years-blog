package cn.qingweico.article.config;

import org.springframework.boot.task.TaskSchedulerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class ArticleSchedulingConfig {

    @Bean
    @Primary
    public ThreadPoolTaskScheduler taskScheduler(TaskSchedulerBuilder builder) {
        // Spring 5.2 also advertises a SockJS scheduler for raw WebSockets, but its factory returns null.
        return builder.threadNamePrefix("article-scheduling-").build();
    }
}
