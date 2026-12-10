CREATE TABLE IF NOT EXISTS gy_inbox_notice (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    recipient_id VARCHAR(32) NOT NULL,
    actor_id VARCHAR(32) NOT NULL,
    kind VARCHAR(20) NOT NULL,
    subject_id VARCHAR(32) NOT NULL,
    article_id VARCHAR(32) NOT NULL,
    comment_id VARCHAR(32) DEFAULT NULL,
    preview VARCHAR(240) NOT NULL DEFAULT '',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    read_at DATETIME(3) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_inbox_notice_event (recipient_id, kind, actor_id, subject_id),
    KEY idx_inbox_notice_list (recipient_id, kind, id),
    KEY idx_inbox_notice_unread (recipient_id, read_at, kind)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS gy_direct_message (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sender_id VARCHAR(32) NOT NULL,
    recipient_id VARCHAR(32) NOT NULL,
    client_id VARCHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    body VARCHAR(2000) NOT NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    read_at DATETIME(3) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_direct_message_request (sender_id, client_id),
    KEY idx_direct_message_out (sender_id, recipient_id, id),
    KEY idx_direct_message_in (recipient_id, sender_id, id),
    KEY idx_direct_message_unread (recipient_id, read_at, sender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
