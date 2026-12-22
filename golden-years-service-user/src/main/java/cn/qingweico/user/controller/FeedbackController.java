package cn.qingweico.user.controller;

import cn.qingweico.core.base.BaseController;
import cn.qingweico.entity.User;
import cn.qingweico.global.RedisConst;
import cn.qingweico.result.Response;
import cn.qingweico.result.Result;
import cn.qingweico.user.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 门户用户提交反馈、查询本人的处理进度 
 *
 * @author zqw
 * @date 2026/12/15
 */
@RestController
@RequestMapping("/user/feedback")
@RequiredArgsConstructor
public class FeedbackController extends BaseController {
    private final FeedbackService feedback;

    @PostMapping
    public Result submit(@Valid @RequestBody FeedbackService.Submission form, BindingResult errors) {
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null) {
            return Result.r(Response.TICKET_INVALID);
        }
        if (errors.hasErrors()) {
            return Result.error(errors.getAllErrors().get(0).getDefaultMessage());
        }
        try {
            return Result.ok(Map.of("id", feedback.submit(user.getId(), form)));
        } catch (IllegalArgumentException ex) {
            return Result.error(ex.getMessage());
        } catch (DuplicateKeyException ex) {
            return Result.error("截图已用于其他反馈, 请重新选择图片");
        }
    }

    @GetMapping("/mine")
    public Result mine(@RequestParam(defaultValue = "1") int page) {
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null) {
            return Result.r(Response.TICKET_INVALID);
        }
        checkPagingParams(page, 5);
        return Result.ok(feedback.mine(user.getId(), page));
    }
}
