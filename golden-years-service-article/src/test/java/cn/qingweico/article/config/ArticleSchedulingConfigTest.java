package cn.qingweico.article.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.task.TaskSchedulingAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockServletContext;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ArticleSchedulingConfigTest {

    @Test
    void runsScheduledJobsWithPlainWebSocketsEnabled() throws InterruptedException {
        try (AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext()) {
            context.setServletContext(new MockServletContext());
            context.register(PlainWebSocketWithScheduledJob.class,
                    TaskSchedulingAutoConfiguration.class, ArticleSchedulingConfig.class);
            context.refresh();

            CountDownLatch ran = context.getBean(PlainWebSocketWithScheduledJob.class).ran;
            assertTrue(ran.await(3, TimeUnit.SECONDS), "The article scheduler should run jobs");
        }
    }

    @Configuration
    @EnableScheduling
    @EnableWebSocket
    static class PlainWebSocketWithScheduledJob implements WebSocketConfigurer {
        final CountDownLatch ran = new CountDownLatch(1);

        @Override
        public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
            registry.addHandler(new TextWebSocketHandler(), "/inbox/socket");
        }

        @Scheduled(fixedDelay = 100)
        public void scheduledJob() {
            ran.countDown();
        }
    }
}
