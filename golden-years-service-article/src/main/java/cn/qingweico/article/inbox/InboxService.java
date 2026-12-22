package cn.qingweico.article.inbox;

import cn.qingweico.article.inbox.InboxData.Counts;
import cn.qingweico.article.inbox.InboxData.History;
import cn.qingweico.article.inbox.InboxData.Message;
import cn.qingweico.article.inbox.InboxData.Notice;
import cn.qingweico.article.inbox.InboxData.Page;
import cn.qingweico.article.inbox.InboxData.Person;
import cn.qingweico.article.inbox.InboxData.ReadReceipt;
import cn.qingweico.article.inbox.InboxData.ThreadSummary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class InboxService {
    private static final int PAGE_SIZE = 30;
    private static final Pattern USER_ID = Pattern.compile("[A-Za-z0-9_-]{1,32}");
    private static final Pattern CLIENT_ID = Pattern.compile("[A-Za-z0-9_-]{16,36}");

    private final InboxStore store;
    private final InboxEvents events;

    InboxService(InboxStore store, InboxEvents events) {
        this.store = store;
        this.events = events;
    }

    public void articleLiked(String owner, String actor, String article) {
        notice(owner, actor, "ARTICLE_LIKE", article, article, null, "");
    }

    public void commentLiked(String owner, String actor, String article, String comment, String content) {
        notice(owner, actor, "COMMENT_LIKE", comment, article, comment, commentPreview(content));
    }

    public void commentPublished(String owner, String actor, String article, String comment,
                                 boolean reply, String content) {
        notice(owner, actor, reply ? "REPLY" : "ARTICLE_COMMENT", comment, article, comment, commentPreview(content));
    }

    private static String commentPreview(String content) {
        return content == null || content.isBlank() ? "[图片]" : content;
    }

    private void notice(String recipient, String actor, String kind, String subject, String article,
                        String comment, String content) {
        if (recipient == null || recipient.isEmpty() || recipient.equals(actor)) {
            return;
        }
        String text = content == null ? "" : content;
        int size = text.codePointCount(0, text.length());
        String preview = size > 200 ? text.substring(0, text.offsetByCodePoints(0, 199)) + "…" : text;
        try {
            store.putNotice(recipient, actor, kind, subject, article, comment, preview);
        } catch (DuplicateKeyException duplicate) {
            return;
        }
        events.changed(recipient, "notice", null);
    }

    public Counts counts(String viewer) {
        return store.counts(viewer);
    }

    public Page<Notice> notices(String viewer, String category, String before) {
        return page(store.notices(viewer, likes(category), cursor(before), PAGE_SIZE + 1), false);
    }

    public void readNotices(String viewer, String category, String id, boolean through) {
        if (store.readNotices(viewer, likes(category), number(id), through) > 0) {
            events.changed(viewer, "read", null);
        }
    }

    public Page<ThreadSummary> threads(String viewer, String before) {
        return page(store.threads(viewer, cursor(before), PAGE_SIZE + 1), false);
    }

    public History history(String viewer, String peer, String before) {
        validatePeer(viewer, peer);
        Page<Message> messages = page(store.messages(viewer, peer, cursor(before), PAGE_SIZE + 1), true);
        return new History(messages.getItems(), messages.isMore(), store.lastReadMessage(viewer, peer));
    }

    public Person person(String viewer, String peer) {
        validatePeer(viewer, peer);
        Person person = store.person(peer);
        if (person == null) {
            throw new IllegalArgumentException("该用户不存在");
        }
        return person;
    }

    public List<Person> search(String viewer, String input) {
        String term = input == null ? "" : input.trim();
        if (term.length() > 32) {
            throw new IllegalArgumentException("搜索关键词过长");
        }
        return term.isEmpty() ? Collections.emptyList() : store.search(viewer, term);
    }

    @Transactional
    public void readMessages(String viewer, String peer, String through) {
        validatePeer(viewer, peer);
        Long latest = store.lastIncomingMessage(viewer, peer, number(through));
        if (latest != null && store.readMessages(viewer, peer, latest) > 0) {
            events.changed(viewer, "read", null);
            events.readReceipt(peer, new ReadReceipt(viewer, latest.toString()));
        }
    }

    @Transactional
    public Message send(String sender, String peer, String clientId, String input) {
        validatePeer(sender, peer);
        if (clientId == null || !CLIENT_ID.matcher(clientId).matches()) {
            throw new IllegalArgumentException("无效的消息编号");
        }
        String body = input == null ? "" : input.trim();
        if (body.isEmpty() || body.length() > 2000) {
            throw new IllegalArgumentException("请输入 1 至 2000 字的消息");
        }
        Message old = store.existingMessage(sender, clientId);
        if (old != null) {
            return matchMessage(old, peer, body);
        }
        String recipient = store.receivableUserId(peer);
        if (recipient == null) {
            throw new IllegalArgumentException("该用户暂时无法接收私信");
        }
        Message message = matchMessage(store.putMessage(sender, recipient, clientId, body), recipient, body);
        events.changed(recipient, "message", message);
        events.changed(sender, "message", message);
        return message;
    }

    private static Message matchMessage(Message message, String peer, String body) {
        if (!peer.equalsIgnoreCase(message.getRecipientId()) || !body.equals(message.getBody())) {
            throw new IllegalArgumentException("消息编号已被使用");
        }
        return message;
    }

    private static void validatePeer(String viewer, String peer) {
        if (peer == null || !USER_ID.matcher(peer).matches() || viewer.equalsIgnoreCase(peer)) {
            throw new IllegalArgumentException("请选择另一位用户");
        }
    }

    private static boolean likes(String category) {
        if ("likes".equals(category)) {
            return true;
        }
        if ("comments".equals(category)) {
            return false;
        }
        throw new IllegalArgumentException("无效的通知分类");
    }

    private static long cursor(String input) {
        return input == null || input.isEmpty() ? Long.MAX_VALUE : number(input);
    }

    private static long number(String input) {
        try {
            long value = Long.parseLong(input);
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Both malformed and missing cursor values return the same error.
        }
        throw new IllegalArgumentException("无效的消息位置");
    }

    private static <T> Page<T> page(List<T> rows, boolean reverse) {
        boolean more = rows.size() > PAGE_SIZE;
        List<T> items = new ArrayList<>(rows.subList(0, Math.min(rows.size(), PAGE_SIZE)));
        if (reverse) {
            Collections.reverse(items);
        }
        return new Page<>(items, more);
    }
}
