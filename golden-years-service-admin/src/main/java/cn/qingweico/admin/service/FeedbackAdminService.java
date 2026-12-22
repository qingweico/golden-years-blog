package cn.qingweico.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 反馈列表按筛选条件统计各状态的数量, 详情按需加载 
 *
 * @author zqw
 * @date 2026/12/15
 */
@Service
@RequiredArgsConstructor
public class FeedbackAdminService {
    private final NamedParameterJdbcTemplate jdbc;
    private static final String SUMMARY = """
            SELECT f.id,f.title,f.category,f.severity,f.status,f.user_id AS userId,u.nickname,
                   DATE_FORMAT(f.create_time,'%Y-%m-%d %H:%i') AS createTime
            """;
    private static final String FROM = " FROM gy_feedback f LEFT JOIN gy_user u ON u.id=f.user_id ";

    public Map<String, Object> list(String keyword, String category, Integer severity, String status,
                                    boolean urgentFirst, int page, int pageSize) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String where = FROM + " WHERE 1=1";
        if (!keyword.isBlank()) {
            where += " AND (f.id=:keyword OR LOCATE(:keyword,f.title)>0 OR LOCATE(:keyword,u.nickname)>0)";
            params.addValue("keyword", keyword);
        }
        if (!category.isBlank()) {
            where += " AND f.category=:category";
            params.addValue("category", category);
        }
        if (severity != null) {
            where += " AND f.severity=:severity";
            params.addValue("severity", severity);
        }
        Map<String, Long> counts = new LinkedHashMap<>();
        jdbc.query("SELECT f.status,COUNT(*)" + where + " GROUP BY f.status", params, rs -> {
            counts.put(rs.getString(1), rs.getLong(2));
        });
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        counts.put("ALL", total);
        if (!status.isBlank()) {
            where += " AND f.status=:status";
            params.addValue("status", status);
            total = counts.getOrDefault(status, 0L);
        }
        // 使用 MySQL 的偏移量在前写法, 避免 Druid Wall 改写 LIMIT ... OFFSET ... 后参数颠倒 
        params.addValue("offset", (page - 1L) * pageSize).addValue("size", pageSize);
        String order = urgentFirst ? "f.severity DESC, " : "";
        List<Map<String, Object>> rows = jdbc.queryForList(SUMMARY + """
                ,(SELECT COUNT(*) FROM gy_feedback_image WHERE feedback_id=f.id) AS imageCount
                """ + where + " ORDER BY " + order + "f.create_time DESC,f.id DESC LIMIT :offset, :size", params);
        return Map.of("rows", rows, "totalNumber", total, "counts", counts);
    }

    public Map<String, Object> detail(String id) {
        Map<String, String> params = Map.of("id", id);
        List<Map<String, Object>> rows = jdbc.queryForList(SUMMARY + """
                ,f.description,f.page_path AS pagePath,f.reply,f.version,a.user_name AS handler,
                 DATE_FORMAT(f.update_time,'%Y-%m-%d %H:%i') AS updateTime
                """ + FROM + " LEFT JOIN sys_user a ON a.user_id=f.handled_by WHERE f.id=:id", params);
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> detail = rows.get(0);
        detail.put("imageIds", jdbc.queryForList("SELECT file_id FROM gy_feedback_image "
                + "WHERE feedback_id=:id ORDER BY position_no", params, String.class));
        return detail;
    }

    public boolean handle(String id, String status, String reply, int version, String actor) {
        return jdbc.update("""
                UPDATE gy_feedback SET status=:status, reply=:reply, handled_by=:actor, version=version+1
                WHERE id=:id AND version=:version
                """, Map.of("status", status, "reply", reply, "actor", actor, "id", id, "version", version)) == 1;
    }
}
