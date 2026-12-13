package cn.qingweico.files.repository;

import cn.qingweico.files.model.FileRecord;
import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.util.PagedResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
            throw new IllegalArgumentException("存储配置已变更，请重试");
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

    public String findImageUsage(String id) {
        // The gateway host may have changed since upload. Match the complete media ID in URLs and markup.
        String media = "/fs/media/" + Pattern.quote(id) + "([^A-Za-z0-9_-]|$)";
        return jdbc.queryForObject("SELECT CASE "
                        + "WHEN EXISTS (SELECT 1 FROM gy_user WHERE face REGEXP ?) THEN '用户头像' "
                        + "WHEN EXISTS (SELECT 1 FROM sys_user WHERE avatar REGEXP ?) THEN '管理员头像' "
                        + "WHEN EXISTS (SELECT 1 FROM gy_website_config WHERE logo REGEXP ?) THEN '网站 Logo' "
                        + "WHEN EXISTS (SELECT 1 FROM gy_article WHERE cover REGEXP ? OR content REGEXP ?) "
                        + "THEN '文章封面或正文' END",
                String.class, media, media, media, media, media);
    }

    public void remove(String id) {
        jdbc.update("DELETE FROM gy_file_manage WHERE id = ?", id);
    }

    public PagedResult list(String name, String storage, int page, int pageSize) {
        String where = " FROM gy_file_manage WHERE (? = '' OR LOCATE(?, original_name) > 0) "
                + "AND (? = '' OR storage = ?)";
        Long total = jdbc.queryForObject("SELECT COUNT(*)" + where, Long.class, name, name, storage, storage);
        PagedResult result = new PagedResult();
        result.setCurrentPage(page);
        result.setTotalNumber(total);
        result.setTotalPage((total + pageSize - 1) / pageSize);
        result.setRows(jdbc.query("SELECT " + COLUMNS + where + " ORDER BY create_time DESC, id DESC LIMIT ? OFFSET ?",
                MAPPER, name, name, storage, storage, pageSize, (page - 1L) * pageSize));
        return result;
    }
}
