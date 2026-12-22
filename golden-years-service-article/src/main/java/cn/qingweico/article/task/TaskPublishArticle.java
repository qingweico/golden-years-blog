package cn.qingweico.article.task;

import cn.qingweico.article.config.ArticlePublishRedisConfig.Queues;
import cn.qingweico.article.service.ArticleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.PreDestroy;
import java.time.ZoneOffset;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
/**
 * {@code @Configuration  @EnableScheduling}
 * 定时发表文章
 *
 * @author zqw
 * @date 2021/9/11
 */
@Slf4j
@Component
public class TaskPublishArticle {
    private final ObjectProvider<Queues> queues;
    private final ArticleService articles;
    private final ExecutorService consumer = Executors.newSingleThreadExecutor(
            task -> new Thread(task, "article-publish-consumer"));

    public TaskPublishArticle(ObjectProvider<Queues> queues, ArticleService articles) {
        this.queues = queues;
        this.articles = articles;
    }

    @TransactionalEventListener
    public void enqueue(ArticlePublicationScheduled article) {
        try {
            Queues connected = queues.getObject();
            long due = article.publishTime().toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
            long delay = Math.max(0L, due - System.currentTimeMillis());
            connected.delayed().offer(article.articleId(), delay, TimeUnit.MILLISECONDS);
        } catch (RuntimeException e) {
            log.warn("文章 {} 入队失败, 将由定时任务补发", article.articleId(), e);
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startConsumer() {
        consumer.execute(() -> {
            try {
                while (!Thread.currentThread().isInterrupted() && !consumer.isShutdown()) {
                    try {
                        String articleId = queues.getObject().ready().take();
                        articles.timelyPublishArticle(articleId);
                    } catch (RuntimeException e) {
                        if (consumer.isShutdown()) {
                            return;
                        }
                        log.warn("文章发布消费者异常, 稍后重试", e);
                        TimeUnit.SECONDS.sleep(5);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    @Scheduled(fixedDelayString = "${article.publish.recovery-delay-ms:60000}")
    public void publishArticles() {
        articles.timedPublishArticle();
    }

    @PreDestroy
    public void stopConsumer() {
        consumer.shutdownNow();
    }
}
