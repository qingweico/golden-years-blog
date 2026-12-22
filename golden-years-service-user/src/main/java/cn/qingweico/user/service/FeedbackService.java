package cn.qingweico.user.service;

import cn.qingweico.util.PagedResult;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.*;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * 用户身份由当前登录会话确定 反馈和截图关联在同一事务中写入 
 *
 * @author zqw
 * @date 2026/12/15
 */
@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final JdbcTemplate jdbc;

    public record Submission(
            @NotNull @Pattern(regexp = "[0-9a-f]{32}", message = "提交标识无效, 请重新打开反馈窗口") String requestKey,
            @NotBlank(message = "请填写问题") @Size(max = 100, message = "问题最多 100 字") String title,
            @NotNull(message = "请选择问题分类")
            @Pattern(regexp = "STYLE|FUNCTION|IMPROVEMENT|PERFORMANCE|CONTENT|OTHER", message = "问题分类无效") String category,
            @Min(value = 1, message = "请选择严重等级") @Max(value = 4, message = "严重等级无效") int severity,
            @NotBlank(message = "请填写详细描述") @Size(max = 3000, message = "详细描述最多 3000 字") String description,
            @Size(max = 255) @Pattern(regexp = "(?:/(?!/)[\\w/.-]*)?", message = "页面路径无效") String pagePath,
            @Size(max = 5, message = "最多上传 5 张截图")
            List<@NotNull @Pattern(regexp = "[0-9]{1,32}", message = "截图编号无效") String> imageIds) {
    }

    @Transactional
    public String submit(String userId, Submission form) {
        List<String> images = form.imageIds() == null ? List.of() : form.imageIds();
        if (new HashSet<>(images).size() != images.size()) {
            throw new IllegalArgumentException("请勿重复添加同一张截图");
        }
        String id = IdWorker.getIdStr();
        // 请求超时后用原标识重试, 返回同一个编号, 不重复写入截图 
        jdbc.update("""
                INSERT INTO gy_feedback (id,user_id,request_key,title,category,severity,description,page_path)
                VALUES (?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE id=id
                """, id, userId, form.requestKey(), form.title().strip(), form.category(), form.severity(),
                form.description().strip(), form.pagePath() == null ? "" : form.pagePath());
        String saved = jdbc.queryForObject("SELECT id FROM gy_feedback WHERE user_id=? AND request_key=?",
                String.class, userId, form.requestKey());
        if (!id.equals(saved)) {
            return saved;
        }
        for (int i = 0; i < images.size(); i++) {
            int linked = jdbc.update("""
                    INSERT INTO gy_feedback_image (feedback_id,position_no,file_id)
                    SELECT ?,?,id FROM gy_file_manage WHERE id=? AND created_by=? AND purpose='feedback-image'
                    AND public_access=0 AND status='ready'
                    """, id, i + 1, images.get(i), "user:" + userId);
            if (linked != 1) {
                throw new IllegalArgumentException("有截图不可用, 请移除后重新上传");
            }
        }
        return id;
    }

    public PagedResult mine(String userId, int page) {
        int size = 5;
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM gy_feedback WHERE user_id=?", Long.class, userId);
        PagedResult result = new PagedResult();
        result.setCurrentPage(page);
        result.setTotalNumber(total);
        result.setTotalPage((total + size - 1) / size);
        // 与管理端保持相同的分页顺序, 避免 Druid Wall 改写 OFFSET 时颠倒参数 
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT f.id,title,category,severity,description,status,reply,page_path AS pagePath,
                       DATE_FORMAT(create_time,'%Y-%m-%d %H:%i') AS createTime,
                       DATE_FORMAT(update_time,'%Y-%m-%d %H:%i') AS updateTime,
                       (SELECT GROUP_CONCAT(file_id ORDER BY position_no) FROM gy_feedback_image
                        WHERE feedback_id=f.id) AS imageIds
                FROM gy_feedback f WHERE user_id=? ORDER BY create_time DESC,id DESC LIMIT ?, ?
                """, userId, (page - 1L) * size, size);
        for (Map<String, Object> row : rows) {
            String ids = (String) row.get("imageIds");
            row.put("imageIds", ids == null ? List.of() : List.of(ids.split(",")));
        }
        result.setRows(rows);
        return result;
    }
}
