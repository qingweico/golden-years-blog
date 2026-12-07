package cn.qingweico.article.controller;

import cn.qingweico.article.mapper.CommentsMapper;
import cn.qingweico.core.base.BaseController;
import cn.qingweico.result.Result;
import cn.qingweico.util.PagedResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment/admin")
public class AdminCommentController extends BaseController {
    private final CommentsMapper comments;

    public AdminCommentController(CommentsMapper comments) {
        this.comments = comments;
    }

    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "") String nickname,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        checkPagingParams(page, pageSize);
        int size = Math.min(pageSize, 100);
        PagedResult result = new PagedResult();
        result.setRows(comments.listForAdmin(nickname, (page - 1L) * size, size));
        result.setTotalNumber(comments.countForAdmin(nickname));
        result.setCurrentPage(page);
        return Result.ok(result);
    }

    @DeleteMapping("/{ids}")
    public Result remove(@PathVariable List<String> ids) {
        comments.deleteBatchIds(ids);
        return Result.ok();
    }
}
