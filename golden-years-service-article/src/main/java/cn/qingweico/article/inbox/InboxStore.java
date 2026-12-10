package cn.qingweico.article.inbox;

import cn.qingweico.article.inbox.InboxData.Counts;
import cn.qingweico.article.inbox.InboxData.Message;
import cn.qingweico.article.inbox.InboxData.Notice;
import cn.qingweico.article.inbox.InboxData.Person;
import cn.qingweico.article.inbox.InboxData.ThreadSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Repository
class InboxStore {
    private static final String MESSAGE_COLUMNS =
            "id, client_id, sender_id, recipient_id, body, created_at, read_at";

    private final JdbcTemplate jdbc;

    InboxStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    void putNotice(String recipient, String actor, String kind, String subject, String article,
                   String comment, String preview) {
        jdbc.update("INSERT INTO gy_inbox_notice "
                        + "(recipient_id, actor_id, kind, subject_id, article_id, comment_id, preview, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, UTC_TIMESTAMP(3))",
                recipient, actor, kind, subject, article, comment, preview);
    }

    Counts counts(String viewer) {
        return jdbc.queryForObject("SELECT "
                        + "(SELECT COUNT(*) FROM gy_inbox_notice WHERE recipient_id = ? AND read_at IS NULL "
                        + "AND kind IN ('ARTICLE_LIKE', 'COMMENT_LIKE')) AS likes, "
                        + "(SELECT COUNT(*) FROM gy_inbox_notice WHERE recipient_id = ? AND read_at IS NULL "
                        + "AND kind IN ('ARTICLE_COMMENT', 'REPLY')) AS comments, "
                        + "(SELECT COUNT(*) FROM gy_direct_message WHERE recipient_id = ? AND read_at IS NULL) AS messages",
                (rs, row) -> new Counts(rs.getLong("likes"), rs.getLong("comments"), rs.getLong("messages")),
                viewer, viewer, viewer);
    }

    List<Notice> notices(String viewer, boolean likes, long before, int limit) {
        return jdbc.query("SELECT n.id, n.kind, n.article_id, a.title AS article_title, n.comment_id, "
                        + "n.preview, n.created_at, n.read_at, n.actor_id, u.nickname, u.face "
                        + "FROM gy_inbox_notice n LEFT JOIN gy_user u ON u.id = n.actor_id "
                        + "LEFT JOIN gy_article a ON a.id = n.article_id "
                        + "WHERE n.recipient_id = ? AND n.kind IN " + noticeKinds(likes)
                        + " AND n.id < ? ORDER BY n.id DESC LIMIT ?",
                (rs, row) -> new Notice(rs.getString("id"), rs.getString("kind"), rs.getString("article_id"),
                        rs.getString("article_title"), rs.getString("comment_id"), rs.getString("preview"),
                        person(rs, "actor_id"), createdAt(rs), rs.getTimestamp("read_at") != null),
                viewer, before, limit);
    }

    int readNotices(String viewer, boolean likes, long id, boolean through) {
        return jdbc.update("UPDATE gy_inbox_notice SET read_at = UTC_TIMESTAMP(3) "
                        + "WHERE recipient_id = ? AND read_at IS NULL AND kind IN " + noticeKinds(likes)
                        + (through ? " AND id <= ?" : " AND id = ?"), viewer, id);
    }

    List<ThreadSummary> threads(String viewer, long before, int limit) {
        return jdbc.query("SELECT m.id, m.client_id, m.sender_id, m.recipient_id, m.body, m.created_at, m.read_at, "
                        + "u.nickname, u.face, "
                        + "(SELECT COUNT(*) FROM gy_direct_message unread "
                        + "WHERE unread.recipient_id = ? AND unread.sender_id = t.peer AND unread.read_at IS NULL) AS unread "
                        + "FROM (SELECT peer, MAX(id) AS latest_id FROM ("
                        + "SELECT recipient_id AS peer, id FROM gy_direct_message WHERE sender_id = ? "
                        + "UNION ALL SELECT sender_id, id FROM gy_direct_message WHERE recipient_id = ?"
                        + ") pairs GROUP BY peer HAVING MAX(id) < ? ORDER BY latest_id DESC LIMIT ?) t "
                        + "JOIN gy_direct_message m ON m.id = t.latest_id "
                        + "LEFT JOIN gy_user u ON u.id = t.peer ORDER BY m.id DESC",
                (rs, row) -> new ThreadSummary(
                        new Person(peerFor(viewer, rs), rs.getString("nickname"), rs.getString("face")),
                        message(rs), rs.getLong("unread")), viewer, viewer, viewer, before, limit);
    }

    List<Message> messages(String viewer, String peer, long before, int limit) {
        return jdbc.query("SELECT " + MESSAGE_COLUMNS + " FROM gy_direct_message WHERE id < ? AND "
                        + "((sender_id = ? AND recipient_id = ?) OR (sender_id = ? AND recipient_id = ?)) "
                        + "ORDER BY id DESC LIMIT ?", (rs, row) -> message(rs), before, viewer, peer, peer, viewer, limit);
    }

    String lastReadMessage(String viewer, String peer) {
        return jdbc.queryForObject("SELECT MAX(id) FROM gy_direct_message "
                        + "WHERE sender_id = ? AND recipient_id = ? AND read_at IS NOT NULL",
                String.class, viewer, peer);
    }

    Long lastIncomingMessage(String viewer, String peer, long through) {
        return jdbc.queryForObject("SELECT MAX(id) FROM gy_direct_message "
                        + "WHERE recipient_id = ? AND sender_id = ? AND id <= ?",
                Long.class, viewer, peer, through);
    }

    int readMessages(String viewer, String peer, long through) {
        return jdbc.update("UPDATE gy_direct_message SET read_at = UTC_TIMESTAMP(3) "
                        + "WHERE recipient_id = ? AND sender_id = ? AND read_at IS NULL AND id <= ?",
                viewer, peer, through);
    }

    Person person(String id) {
        List<Person> people = jdbc.query("SELECT id, nickname, face FROM gy_user WHERE id = ?",
                (rs, row) -> person(rs, "id"), id);
        return people.isEmpty() ? null : people.get(0);
    }

    List<Person> search(String viewer, String term) {
        return jdbc.query("SELECT id, nickname, face FROM gy_user "
                        + "WHERE id <> ? AND available = '1' AND LOCATE(?, nickname) > 0 "
                        + "ORDER BY nickname, id LIMIT 20", (rs, row) -> person(rs, "id"), viewer, term);
    }

    String receivableUserId(String id) {
        List<String> users = jdbc.queryForList("SELECT id FROM gy_user WHERE id = ? AND available = '1'",
                String.class, id);
        return users.isEmpty() ? null : users.get(0);
    }

    Message existingMessage(String sender, String clientId) {
        List<Message> messages = jdbc.query("SELECT " + MESSAGE_COLUMNS + " FROM gy_direct_message "
                        + "WHERE sender_id = ? AND client_id = ?", (rs, row) -> message(rs), sender, clientId);
        return messages.isEmpty() ? null : messages.get(0);
    }

    Message putMessage(String sender, String recipient, String clientId, String body) {
        jdbc.update("INSERT INTO gy_direct_message (sender_id, recipient_id, client_id, body, created_at) "
                + "VALUES (?, ?, ?, ?, UTC_TIMESTAMP(3)) "
                + "ON DUPLICATE KEY UPDATE id = id", sender, recipient, clientId, body);
        return jdbc.queryForObject("SELECT " + MESSAGE_COLUMNS + " FROM gy_direct_message "
                        + "WHERE sender_id = ? AND client_id = ? FOR UPDATE",
                (rs, row) -> message(rs), sender, clientId);
    }

    private static String noticeKinds(boolean likes) {
        return likes ? "('ARTICLE_LIKE', 'COMMENT_LIKE')" : "('ARTICLE_COMMENT', 'REPLY')";
    }

    private static Person person(ResultSet rs, String idColumn) throws SQLException {
        return new Person(rs.getString(idColumn), rs.getString("nickname"), rs.getString("face"));
    }

    private static Message message(ResultSet rs) throws SQLException {
        return new Message(rs.getString("id"), rs.getString("client_id"), rs.getString("sender_id"),
                rs.getString("recipient_id"), rs.getString("body"), createdAt(rs),
                rs.getTimestamp("read_at") != null);
    }

    private static String createdAt(ResultSet rs) throws SQLException {
        return rs.getObject("created_at", LocalDateTime.class).toInstant(ZoneOffset.UTC).toString();
    }

    private static String peerFor(String viewer, ResultSet rs) throws SQLException {
        return viewer.equals(rs.getString("sender_id")) ? rs.getString("recipient_id") : rs.getString("sender_id");
    }
}
