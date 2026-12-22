package cn.qingweico.admin.controller;

import cn.qingweico.admin.service.FeedbackAdminService;
import cn.qingweico.core.base.BaseController;
import cn.qingweico.result.Result;
import cn.qingweico.security.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

/**
 * 反馈问题管理 查看与处理分开授权 
 *
 * @author zqw
 * @date 2026/12/15
 */
@RestController
@RequestMapping("/system/feedback")
@RequiredArgsConstructor
public class FeedbackAdminController extends BaseController {
    private final FeedbackAdminService feedback;

    @PreAuthorize("@ss.hasPermi('blog:feedback:list')")
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(required = false) Integer severity,
                       @RequestParam(defaultValue = "") String status,
                       @RequestParam(defaultValue = "false") boolean urgentFirst,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int pageSize) {
        checkPagingParams(page, pageSize);
        return Result.ok(feedback.list(keyword.strip(), category, severity, status, urgentFirst,
                page, Math.min(pageSize, 100)));
    }

    @PreAuthorize("@ss.hasPermi('blog:feedback:list')")
    @GetMapping("/{id}")
    public Result detail(@PathVariable String id) {
        Map<String, Object> detail = feedback.detail(id);
        if (detail == null) {
            return Result.error("反馈不存在, 请刷新列表");
        }
        return Result.ok(detail);
    }

    public record Handling(String status, String reply, Integer version) {
    }

    @PreAuthorize("@ss.hasPermi('blog:feedback:list') and @ss.hasPermi('blog:feedback:handle')")
    @PutMapping("/{id}")
    public Result handle(@PathVariable String id, @RequestBody Handling form) {
        if (form.version() == null || form.status() == null
                || !Set.of("PROCESSING", "RESOLVED", "CLOSED").contains(form.status())) {
            return Result.error("请选择处理状态");
        }
        String reply = form.reply() == null ? "" : form.reply().strip();
        if (reply.length() > 1000) {
            return Result.error("回复最多 1000 字");
        }
        if (!"PROCESSING".equals(form.status()) && reply.isBlank()) {
            return Result.error("解决或关闭反馈时请向用户说明处理结果");
        }
        if (!feedback.handle(id, form.status(), reply, form.version(), SecurityUtils.getUserId())) {
            return Result.error("该反馈已被更新, 请重新打开详情查看最新内容");
        }
        return Result.ok();
    }
}
