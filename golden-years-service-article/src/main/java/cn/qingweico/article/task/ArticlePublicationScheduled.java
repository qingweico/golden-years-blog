package cn.qingweico.article.task;

import java.time.LocalDateTime;

public record ArticlePublicationScheduled(String articleId, LocalDateTime publishTime) {
}
