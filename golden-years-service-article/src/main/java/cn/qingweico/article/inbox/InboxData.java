package cn.qingweico.article.inbox;

import lombok.Value;

import java.util.List;

public final class InboxData {
    private InboxData() {}

    @Value
    public static class Person {
        String id;
        String nickname;
        String face;
    }

    @Value
    public static class Notice {
        String id;
        String kind;
        String articleId;
        String articleTitle;
        String commentId;
        String preview;
        Person actor;
        String createdAt;
        boolean read;
    }

    @Value
    public static class Message {
        String id;
        String clientId;
        String senderId;
        String recipientId;
        String body;
        String createdAt;
        boolean read;
    }

    @Value
    public static class ReadReceipt {
        String peer;
        String through;
    }

    @Value
    public static class History {
        List<Message> items;
        boolean more;
        String readThrough;
    }

    @Value
    public static class ThreadSummary {
        Person peer;
        Message latest;
        long unread;
    }

    @Value
    public static class Counts {
        long likes;
        long comments;
        long messages;
    }

    @Value
    public static class Page<T> {
        List<T> items;
        boolean more;
    }
}
