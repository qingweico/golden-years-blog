package cn.qingweico.article.controller;

import cn.qingweico.core.base.BaseController;
import cn.qingweico.article.service.CommentPortalService;
import cn.qingweico.entity.User;
import cn.qingweico.exception.CustomException;
import cn.qingweico.entity.model.CommentReply;
import cn.qingweico.global.RedisConst;
import cn.qingweico.result.Result;
import cn.qingweico.result.Response;
import cn.qingweico.util.PagedResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author zqw
 * @date 2021/9/13
 */
@Api(value = "文章评论相关的接口定义", tags = {"文章评论相关的接口定义"})
@RequestMapping("comment")
@RestController
public class CommentController extends BaseController {


    @Resource
    private CommentPortalService commentPortalService;

    @ApiOperation(value = "发布新评论", notes = "发布新评论", httpMethod = "POST")
    @PostMapping("/publish")
    public Result publish(@RequestBody @Valid CommentReply commentReply) {

        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null) {
            return Result.r(Response.TICKET_INVALID);
        }
        commentReply.setUserId(user.getId());
        commentPortalService.publishComment(commentReply);
        return Result.r(Response.COMMENT_SUCCESS);
    }

    @ApiOperation(value = "查看文章的评论列表", notes = "查看文章的评论列表", httpMethod = "GET")
    @GetMapping("/list")
    public Result list(@RequestParam String articleId,
                       @RequestParam Integer page,
                       @RequestParam Integer pageSize,
                       @RequestParam(required = false) String focus,
                       @RequestHeader(value = "Authorization", required = false) String token) {
        checkPagingParams(page, pageSize);
        User viewer = null;
        if (token != null && !token.isEmpty()) {
            try {
                viewer = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
            } catch (CustomException ignored) {
                // An expired session can still read public comments.
            }
        }
        PagedResult res = commentPortalService.queryArticleComments(articleId,
                viewer == null ? null : viewer.getId(),
                page,
                pageSize, focus);
        return Result.ok(res);
    }

    @PostMapping("/like/{id}")
    public Result setLike(@PathVariable("id") String commentId, @RequestParam boolean liked) {
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null) {
            return Result.r(Response.TICKET_INVALID);
        }
        return commentPortalService.setLike(commentId, user.getId(), liked)
                ? Result.ok() : Result.error("评论不存在或不可见");
    }

    @ApiOperation(value = "作者查看我的评论管理列表", notes = "作者查看我的评论管理列表", httpMethod = "GET")
    @GetMapping("/user/list")
    public Result userCommentList(@RequestParam String userId,
                                  @RequestParam Integer page,
                                  @RequestParam Integer pageSize) {
        checkPagingParams(page, pageSize);
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null) return Result.r(Response.TICKET_INVALID);
        if (!userId.equals(user.getId())) return Result.r(Response.NO_AUTH);
        PagedResult res = commentPortalService.queryUserComments(user.getId(),
                page,
                pageSize);
        return Result.ok(res);
    }

    @ApiOperation(value = "作者删除评论", notes = "作者删除评论", httpMethod = "POST")
    @PostMapping("/user/delete/{id}")
    public Result deleteComment(@PathVariable("id") String commentId) {
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null) {
            return Result.r(Response.TICKET_INVALID);
        }
        if (!commentPortalService.delete(commentId, user.getId())) {
            return Result.error("评论不存在或无权删除");
        }
        return Result.r(Response.DELETE_SUCCESS);
    }
}
