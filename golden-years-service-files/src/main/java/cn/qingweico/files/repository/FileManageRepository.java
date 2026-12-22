package cn.qingweico.files.repository;

import cn.qingweico.files.model.FileRecord;
import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.files.model.FileUploadRule;
import cn.qingweico.util.PagedResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Repository
public class FileManageRepository {
    private static final String COLUMNS = "id, original_name, extension, content_type, size_bytes, storage, "
            + "object_key, purpose, public_access, status, created_by, create_time, update_time";
    private static final RowMapper<FileRecord> MAPPER = (rs, row) -> {
        FileRecord file = new FileRecord();
        file.setId(rs.getString("id"));
        file.setOriginalName(rs.getString("original_name"));
        file.setExtension(rs.getString("extension"));
        file.setContentType(rs.getString("content_type"));
        file.setSizeBytes(rs.getLong("size_bytes"));
        file.setStorage(rs.getString("storage"));
        file.setObjectKey(rs.getString("object_key"));
        file.setPurpose(rs.getString("purpose"));
        file.setPublicAccess(rs.getBoolean("public_access"));
        file.setStatus(rs.getString("status"));
        file.setCreatedBy(rs.getString("created_by"));
        file.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        file.setUpdateTime(rs.getTimestamp("update_time").toLocalDateTime());
        return file;
    };

    private final JdbcTemplate jdbc;

    private final FileStorageConfigRepository configs;

    public FileManageRepository(JdbcTemplate jdbc, FileStorageConfigRepository configs) {
        this.jdbc = jdbc;
        this.configs = configs;
    }

    // Reserve the location before writing bytes so a concurrent configuration change cannot orphan the file.
    @Transactional
    public void insert(FileRecord file, FileStorageType selected) {
        FileStorageType current = configs.lockStorage(file.getStorage());
        if (current == null || !current.isEnabledUpload() || !current.sameLocation(selected)) {
            throw new IllegalArgumentException("存储配置已变更, 请重试");
        }
        jdbc.update("INSERT INTO gy_file_manage (id, original_name, extension, content_type, size_bytes, "
                        + "storage, object_key, purpose, public_access, status, created_by) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', ?)",
                file.getId(), file.getOriginalName(), file.getExtension(), file.getContentType(),
                file.getSizeBytes(), file.getStorage(), file.getObjectKey(),
                file.getPurpose(), file.isPublicAccess(), file.getCreatedBy());
    }

    public void finish(String id, String status) {
        int updated = jdbc.update("UPDATE gy_file_manage SET status = ? WHERE id = ? AND status = 'pending'", status, id);
        if (updated != 1) {
            throw new IllegalStateException("File record is not pending");
        }
    }

    public FileRecord findReady(String id, boolean publicOnly) {
        List<FileRecord> rows = jdbc.query("SELECT " + COLUMNS + " FROM gy_file_manage "
                        + "WHERE id = ? AND status = 'ready'" + (publicOnly ? " AND public_access = 1" : ""),
                MAPPER, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public FileRecord lockForRemoval(String id) {
        return jdbc.query("SELECT " + COLUMNS + " FROM gy_file_manage WHERE id = ? FOR UPDATE", MAPPER, id)
                .stream().findFirst().orElse(null);
    }

    // 筛选和删除共用引用范围 域名可以变化, 文件 ID 必须完整匹配 
    private static final String IMAGE_USAGE = """
            CASE WHEN EXISTS (SELECT 1 FROM gy_user WHERE face REGEXP %1$s) THEN '用户头像'
                 WHEN EXISTS (SELECT 1 FROM sys_user WHERE avatar REGEXP %1$s) THEN '管理员头像'
                 WHEN EXISTS (SELECT 1 FROM gy_website_config WHERE logo REGEXP %1$s) THEN '网站 Logo'
                 WHEN EXISTS (SELECT 1 FROM gy_article WHERE cover REGEXP %1$s OR content REGEXP %1$s)
                 THEN '文章封面或正文'
                 WHEN EXISTS (SELECT 1 FROM gy_comment WHERE img_src REGEXP %1$s) THEN '评论附图' END
            """;
    private static final String MEDIA_END = "([^A-Za-z0-9_-]|$)";

    public String findImageUsage(String id) {
        String media = "/fs/media/" + Pattern.quote(id) + MEDIA_END;
        return jdbc.queryForObject("SELECT " + IMAGE_USAGE.formatted("?"),
                String.class, media, media, media, media, media, media);
    }

    public boolean isFeedbackImageLinked(String id) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM gy_feedback_image WHERE file_id=?)", Boolean.class, id));
    }

    public void remove(String id) {
        jdbc.update("DELETE FROM gy_file_manage WHERE id = ?", id);
    }

    public PagedResult list(String name, String storage, String purpose, int page, int pageSize, String filter) {
        String where = " FROM gy_file_manage f WHERE (? = '' OR LOCATE(?, original_name) > 0) "
                + "AND (? = '' OR storage = ?)";
        List<Object> args = new ArrayList<>(List.of(name, name, storage, storage));
        if (!purpose.isEmpty()) {
            where += " AND f.purpose = ?";
            args.add(purpose);
        }
        if ("unused-feedback-images".equals(filter)) {
            // 避免将用户正在提交或准备重试的截图列为待清理附件 
            where += " AND f.purpose='feedback-image' AND f.public_access=0 AND f.status='ready'"
                    + " AND f.create_time < DATE_SUB(NOW(), INTERVAL 1 DAY)"
                    + " AND NOT EXISTS (SELECT 1 FROM gy_feedback_image i WHERE i.file_id=f.id)";
        } else if ("unused-article-images".equals(filter) || "unused-comment-images".equals(filter)) {
            // 用途区分上传入口, 判断是否可清理时仍检查所有引用, 防止跨用途误删 
            args.add("unused-comment-images".equals(filter) ? FileUploadRule.COMMENT : FileUploadRule.ARTICLE);
            // MySQL 的 sys_user.avatar 与业务表排序规则不同, 显式转换后再指定正则的比较规则 
            String media = "CONVERT(CONCAT('/fs/media/', f.id, '" + MEDIA_END
                    + "') USING utf8mb4) COLLATE utf8mb4_unicode_ci";
            where += " AND f.purpose = ? AND f.public_access = 1 AND f.status = 'ready' AND "
                    + IMAGE_USAGE.formatted(media) + " IS NULL";
        }
        Long total = jdbc.queryForObject("SELECT COUNT(*)" + where, Long.class, args.toArray());
        PagedResult result = new PagedResult();
        result.setCurrentPage(page);
        result.setTotalNumber(total);
        result.setTotalPage((total + pageSize - 1) / pageSize);
        args.add(pageSize);
        args.add((page - 1L) * pageSize);
        result.setRows(jdbc.query("SELECT " + COLUMNS + where + " ORDER BY create_time DESC, id DESC LIMIT ? OFFSET ?",
                MAPPER, args.toArray()));
        return result;
    }
}
