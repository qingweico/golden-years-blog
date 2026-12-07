package cn.qingweico.article.controller;

import cn.qingweico.article.service.impl.GenericUserChannel;
import cn.qingweico.core.base.BaseController;
import cn.qingweico.article.service.ArticleDetailService;
import cn.qingweico.article.service.ArticlePortalService;
import cn.qingweico.entity.Favorites;
import cn.qingweico.entity.model.ArticleDetail;
import cn.qingweico.entity.model.CollectArticle;
import cn.qingweico.entity.model.ArticleRelated;
import cn.qingweico.global.SysConst;
import cn.qingweico.global.RedisConst;
import cn.qingweico.result.Result;
import cn.qingweico.result.Response;
import cn.qingweico.util.IpUtils;
import cn.qingweico.util.ServletReqUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author zqw
 * @date 2022/4/15
 */
@Slf4j
@Api(value = "文章详情相关的接口定义", tags = {"文章详情相关的接口定义"})
@RequestMapping("/portal/article")
@RestController
public class ArticleDetailController extends BaseController {
    @Resource
    private ArticlePortalService articlePortalService;
    @Resource
    private ArticleDetailService articleDetailService;
    @Resource
    private GenericUserChannel guc;

    @GetMapping("detail")
    @ApiOperation(value = "文章详情", notes = "文章详情", httpMethod = "GET")
    public Result detail(@RequestParam String articleId) {
        ArticleDetail articleDetail = articlePortalService.queryDetail(articleId);
        if (articleDetail == null) {
            return Result.r(Response.ARTICLE_NOT_EXIST);
        }
        Map<String, Object> map = guc.geAuthorInfo(articleDetail.getAuthorId());
        articleDetail.setAuthorName((String) map.get(SysConst.AUTHOR_NAME));
        articleDetail.setAuthorFace((String) map.get(SysConst.AUTHOR_FACE));
        articleDetail.setStarCounts(getCountsFromRedis(RedisConst.REDIS_ARTICLE_STAR_COUNTS + SysConst.SYMBOL_COLON + articleId));
        articleDetail.setCollectCounts(articleDetailService.countArticleCollectors(articleId));
        articleDetail.setCommentCounts(getCountsFromRedis(RedisConst.REDIS_ARTICLE_COMMENT_COUNTS + SysConst.SYMBOL_COLON + articleId));
        articleDetail.setReadCounts(getCountsFromRedis(RedisConst.REDIS_ARTICLE_READ_COUNTS + SysConst.SYMBOL_COLON + articleId));
        return Result.ok(articleDetail);

    }

    @PostMapping("incPagViews")
    @ApiOperation(value = "文章阅读量累加", notes = "文章阅读量累加", httpMethod = "POST")
    public Result incPagViews(@RequestParam String articleId) {
        HttpServletRequest request = ServletReqUtils.getRequest();
        String visitIp = IpUtils.getRequestIp(request);
        // 设置文章在一分钟内不可重复阅读(即不增加文章阅读量)
        redisCache.setNx60s(RedisConst.REDIS_ARTICLE_ALREADY_READ + SysConst.SYMBOL_COLON + articleId + SysConst.SYMBOL_COLON + visitIp, visitIp);
        redisCache.increment(RedisConst.REDIS_ARTICLE_READ_COUNTS + SysConst.SYMBOL_COLON + articleId, 1);
        return Result.ok();
    }

    @PostMapping("praise")
    @ApiOperation(value = "文章点赞", notes = "文章点赞", httpMethod = "POST")
    public Result praiseArticleById(@RequestBody ArticleRelated praiseArticle) {
        String articleId = praiseArticle.getArticleId();
        String userId = praiseArticle.getUserId();
        // 设置用户点赞标志位(已点赞)
        redisCache.set(RedisConst.REDIS_ARTICLE_ALREADY_STAR +
                SysConst.SYMBOL_COLON + articleId + SysConst.SYMBOL_HYPHEN + userId, "true");
        // 点赞数增加
        redisCache.increment(RedisConst.REDIS_ARTICLE_STAR_COUNTS + SysConst.SYMBOL_COLON + articleId, 1);
        return Result.r(Response.STAR_SUCCESS);
    }

    @PostMapping("unstar")
    @ApiOperation(value = "取消文章点赞", notes = "取消文章点赞", httpMethod = "POST")
    public Result cancelStar(@RequestBody ArticleRelated praiseArticle) {
        String articleId = praiseArticle.getArticleId();
        String userId = praiseArticle.getUserId();
        // 设置用户点赞标志位(未点赞)
        redisCache.del(RedisConst.REDIS_ARTICLE_ALREADY_STAR +
                SysConst.SYMBOL_COLON + articleId + SysConst.SYMBOL_HYPHEN + userId);
        // 点赞数减少
        redisCache.decrement(RedisConst.REDIS_ARTICLE_STAR_COUNTS + SysConst.SYMBOL_COLON + articleId, 1);
        return Result.r(Response.UN_STAR_SUCCESS);
    }


    @GetMapping("getArticleStarCounts")
    @ApiOperation(value = "获取文章点赞量", notes = "获取文章点赞量", httpMethod = "GET")
    public Result getArticleStarCounts(@RequestParam String articleId) {
        String articleStarCounts = redisCache.get(RedisConst.REDIS_ARTICLE_STAR_COUNTS + SysConst.SYMBOL_COLON + articleId);
        return Result.ok(articleStarCounts);
    }

    @PostMapping("isStar")
    @ApiOperation(value = "判断用户是否点赞了该文章", notes = "判断用户是否点赞了该文章", httpMethod = "POST")
    public Result isStar(@RequestBody ArticleRelated praiseArticle) {
        String articleId = praiseArticle.getArticleId();
        String userId = praiseArticle.getUserId();
        String isStar = redisCache.get(RedisConst.REDIS_ARTICLE_ALREADY_STAR +
                SysConst.SYMBOL_COLON + articleId + SysConst.SYMBOL_HYPHEN + userId);
        return Result.ok(StringUtils.isNotBlank(isStar));
    }

    @PostMapping("collect")
    @ApiOperation(value = "文章收藏", notes = "文章收藏", httpMethod = "POST")
    public Result collectArticleById(@RequestBody CollectArticle collectArticle) {
        articleDetailService.collectArticle(collectArticle);
        return Result.r(Response.COLLECT_SUCCESS);
    }

    @PostMapping("isCollect")
    @ApiOperation(value = "判断用户是否收藏了该文章", notes = "判断用户是否收藏了该文章", httpMethod = "POST")
    public Result isCollect(@RequestBody CollectArticle collectArticle) {
        return Result.ok(articleDetailService.isArticleCollected(collectArticle.getUserId(), collectArticle.getArticleId()));
    }

    @GetMapping("getArticleCollectCounts")
    @ApiOperation(value = "获取文章收藏量", notes = "获取文章收藏量", httpMethod = "GET")
    public Result getArticleCollectCounts(@RequestParam String articleId) {
        return Result.ok(articleDetailService.countArticleCollectors(articleId));
    }

    @PostMapping("uncollect")
    @ApiOperation(value = "取消文章收藏", notes = "取消文章收藏", httpMethod = "POST")
    public Result cancelCollect(@RequestBody CollectArticle collectArticle) {
        return Result.r(articleDetailService.cancelCollectArticle(collectArticle)
                ? Response.UN_COLLECT_SUCCESS : Response.SYSTEM_OPERATION_ERROR);
    }

    @GetMapping("getFavorites")
    @ApiOperation(value = "获取我的收藏夹", notes = "获取我的收藏夹", httpMethod = "GET")
    public Result getFavorites(@RequestParam String userId, @RequestParam String articleId) {
        return Result.ok(articleDetailService.getFavoritesByUserId(userId, articleId));
    }

    @PostMapping("createFavorites")
    @ApiOperation(value = "创建收藏夹", notes = "创建收藏夹", httpMethod = "POST")
    public Result createFavorites(@RequestBody Favorites favorites) {
        articleDetailService.createFavorites(favorites);
        return Result.r(Response.CREATE_FAVORITES_SUCCESS);
    }
}
