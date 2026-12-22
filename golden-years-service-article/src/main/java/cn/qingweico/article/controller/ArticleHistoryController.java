package cn.qingweico.article.controller;

import cn.qingweico.article.service.ArticleHistoryService;
import cn.qingweico.core.base.BaseController;
import cn.qingweico.entity.User;
import cn.qingweico.entity.model.ArticleRelated;
import cn.qingweico.entity.model.DeleteArticleHistory;
import cn.qingweico.exception.GraceException;
import cn.qingweico.global.RedisConst;
import cn.qingweico.result.Response;
import cn.qingweico.result.Result;
import cn.qingweico.util.PagedResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author zqw
 * @date 2022/5/6
 */
@Api(value = "文章浏览历史的接口定义", tags = {"文章浏览历史的接口定义"})
@RequestMapping("/article/history")
@RestController
public class ArticleHistoryController extends BaseController {

    @Resource
    private ArticleHistoryService historyService;

    @PostMapping("inc")
    @ApiOperation(value = "用户浏览文章, 增加一条浏览记录", notes = "用户浏览文章, 增加一条浏览记录", httpMethod = "POST")
    public Result add(@RequestBody @Valid ArticleRelated articleRelated) {
        String userId = requireHistoryUser(articleRelated.getUserId());
        historyService.addHistory(userId, articleRelated.getArticleId());
        return Result.ok();
    }


    @GetMapping("getUserHistory")
    @ApiOperation(value = "获取用户的浏览历史", notes = "获取用户的浏览历史", httpMethod = "GET")
    public Result getUserHistory(@RequestParam String userId, @RequestParam Integer pageNum,
                                 @RequestParam Integer pageSize) {
        checkPagingParams(pageNum, pageSize);
        PagedResult histories = historyService.getHistoryList(requireHistoryUser(userId), pageNum, pageSize);
        return Result.ok(histories);
    }

    @PostMapping("delete")
    @ApiOperation(value = "用户删除浏览历史", notes = "用户删除浏览历史", httpMethod = "POST")
    public Result delete(@RequestBody @Valid DeleteArticleHistory history) {
        historyService.deleteHistory(requireHistoryUser(history.getUserId()), history.getDeleteModel());
        return Result.r(Response.CLEAN_HISTORY_SUCCESS);
    }

    private String requireHistoryUser(String requestedUserId) {
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null) {
            GraceException.error(Response.TICKET_INVALID);
        }
        if (!requestedUserId.equals(user.getId())) {
            GraceException.error(Response.UNAUTHORIZED);
        }
        return user.getId();
    }
}
