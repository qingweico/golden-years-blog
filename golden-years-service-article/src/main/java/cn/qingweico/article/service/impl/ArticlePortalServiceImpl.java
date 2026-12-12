package cn.qingweico.article.service.impl;

import cn.qingweico.core.service.BaseService;
import cn.qingweico.article.mapper.ArticleMapper;
import cn.qingweico.article.mapper.CategoryMapper;
import cn.qingweico.article.service.ArticlePortalService;
import cn.qingweico.entity.Article;
import cn.qingweico.entity.Category;
import cn.qingweico.entity.model.ArticleArchive;
import cn.qingweico.entity.model.ArticleClassify;
import cn.qingweico.entity.model.ArticleDetail;
import cn.qingweico.enums.ArticleReviewStatus;
import cn.qingweico.enums.YesOrNo;
import cn.qingweico.global.RedisConst;
import cn.qingweico.global.SysConst;
import cn.qingweico.util.JsonUtils;
import cn.qingweico.util.PagedResult;
import cn.qingweico.util.RedisCache;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zqw
 * @date 2021/9/12
 */
@Slf4j
@Service
public class ArticlePortalServiceImpl extends BaseService implements ArticlePortalService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private RedisCache redisCache;

    @Override
    public PagedResult queryPortalArticleList(String keyword, String category, String tag, Integer page, Integer pageSize) {

        LambdaQueryWrapper<Article> lwq = new LambdaQueryWrapper<>();
        setDefaultArticleCondition(lwq);
        if (StringUtils.isNotBlank(keyword)) {
            lwq.like(Article::getTitle, keyword);
        }
        if (StringUtils.isNotBlank(category)) {
            lwq.eq(Article::getCategoryId, category);
        }
        if (StringUtils.isNotBlank(tag)) {
            lwq.apply("JSON_CONTAINS(CASE WHEN JSON_VALID(tags) THEN tags ELSE '[]' END, JSON_QUOTE({0}))", tag);
        }
        lwq.orderByDesc(Article::getId);
        return queryPage(articleMapper, lwq, page, pageSize);
    }

    @Override
    public List<Article> queryHotArticle() {
        LambdaQueryWrapper<Article> lwq = new LambdaQueryWrapper<>();
        lwq.eq(Article::getIsDelete, YesOrNo.NO.getVal());
        lwq.eq(Article::getArticleType, ArticleReviewStatus.APPROVED.getVal());
        // TODO 分页
        return articleMapper.selectList(lwq);
    }

    @Override
    public PagedResult queryArticleListOfAuthor(String author, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Article> lwq = publishedArticlesByAuthor(author);
        lwq.orderByDesc(Article::getId);
        return queryPage(articleMapper, lwq, page, pageSize);
    }

    private LambdaQueryWrapper<Article> publishedArticlesByAuthor(String author) {
        LambdaQueryWrapper<Article> lwq = new LambdaQueryWrapper<>();
        setDefaultArticleCondition(lwq);
        return lwq.eq(Article::getAuthorId, author);
    }

    @Override
    public List<Article> queryGoodArticleListOfAuthor(String author) {
        return articleMapper.selectList(publishedArticlesByAuthor(author));
    }

    @Override
    public ArticleDetail queryDetail(String articleId) {
        String cacheKey = RedisConst.REDIS_ARTICLE_DETAIL + SysConst.SYMBOL_COLON + articleId;
        String cachedArticleDetail = redisCache.get(cacheKey);
        if (StringUtils.isNotBlank(cachedArticleDetail)) {
            ArticleDetail cached = JsonUtils.jsonToPojo(cachedArticleDetail, ArticleDetail.class);
            if (cached != null && cached.getCreateTime() != null) {
                return cached;
            }
        }

        LambdaQueryWrapper<Article> query = new LambdaQueryWrapper<>();
        query.eq(Article::getId, articleId);
        query.eq(Article::getIsDelete, YesOrNo.NO.getVal());
        query.eq(Article::getIsAppoint, YesOrNo.NO.getVal());
        query.eq(Article::getArticleStatus, ArticleReviewStatus.APPROVED.getVal());
        Article article = articleMapper.selectOne(query);
        if (article == null) {
            return null;
        }
        ArticleDetail detail = new ArticleDetail();
        BeanUtils.copyProperties(article, detail);
        if (article.getCreateTime() != null) {
            detail.setCreateTime(Date.from(article.getCreateTime().toInstant(ZoneOffset.ofHours(8))));
        }
        redisCache.set(cacheKey, JsonUtils.objectToJson(detail));
        return detail;
    }

    @Override
    public Integer queryEachCategoryArticleCount(String categoryId) {
        LambdaQueryWrapper<Article> lwq = new LambdaQueryWrapper<>();
        lwq.eq(Article::getCategoryId, categoryId);
        return articleMapper.selectCount(lwq);
    }

    private void setDefaultArticleCondition(LambdaQueryWrapper<Article> lwq) {
        lwq.orderByDesc(Article::getCreateTime);
        lwq.eq(Article::getIsDelete, YesOrNo.NO.getVal());
        lwq.eq(Article::getIsAppoint, YesOrNo.NO.getVal());
        lwq.eq(Article::getArticleStatus, ArticleReviewStatus.APPROVED.getVal());
    }

    @Override
    public List<Category> queryCategoryList() {
        // 缓存
        String categoriesJson = redisCache.get(RedisConst.REDIS_ARTICLE_CATEGORY);
        List<Category> categories;
        if (StringUtils.isBlank(categoriesJson)) {
            categories = categoryMapper.selectList(null);
            redisCache.set(RedisConst.REDIS_ARTICLE_CATEGORY, JsonUtils.objectToJson(categories));
        } else {
            categories = JsonUtils.jsonToList(categoriesJson, Category.class);
        }
        return categories;
    }

    @Override
    public List<Map<String, Object>> getCategoryListWithArticleCount() {
        return categoryMapper.selectWithArticleCounts();
    }

    @Override
    public PagedResult getArticleListByTime(YearMonth month, String userId, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Article> query = new LambdaQueryWrapper<>(Article.class);
        setDefaultArticleCondition(query);
        query.select(Article::getId, Article::getTitle, Article::getCategoryId, Article::getCreateTime)
                .eq(StringUtils.isNotBlank(userId), Article::getAuthorId, userId)
                .ge(Article::getCreateTime, month.atDay(1).atStartOfDay())
                .lt(Article::getCreateTime, month.plusMonths(1).atDay(1).atStartOfDay())
                .orderByDesc(Article::getId);
        PagedResult result = queryPage(articleMapper, query, page, pageSize);
        List<ArticleArchive> rows = new ArrayList<>();
        for (Object row : result.getRows()) {
            Article article = (Article) row;
            ArticleArchive articleArchive = new ArticleArchive();
            articleArchive.setArticleId(article.getId());
            BeanUtils.copyProperties(article, articleArchive);
            rows.add(articleArchive);
        }
        result.setRows(rows);
        return result;
    }

    @Override
    public List<String> queryArchiveTimeList(String userId) {
        return articleMapper.queryArchiveTimeList(userId);
    }

    @Override
    public PagedResult timeline(String userId, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Article> query = new LambdaQueryWrapper<>();
        setDefaultArticleCondition(query);
        query.eq(StringUtils.isNotBlank(userId), Article::getAuthorId, userId);
        query.orderByDesc(Article::getId);
        return queryPage(articleMapper, query, page, pageSize);
    }

    @Override
    public PagedResult queryArticleListByCategoryId(String userId, String categoryId, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Article> query = new LambdaQueryWrapper<>();
        setDefaultArticleCondition(query);
        query.eq(StringUtils.isNotBlank(userId), Article::getAuthorId, userId);
        query.eq(StringUtils.isNotBlank(categoryId), Article::getCategoryId, categoryId);
        query.orderByDesc(Article::getCreateTime, Article::getId);
        PagedResult result = queryPage(articleMapper, query, page, pageSize);
        List<ArticleClassify> rows = new ArrayList<>();
        for (Object row : result.getRows()) {
            Article article = (Article) row;
            ArticleClassify item = new ArticleClassify();
            BeanUtils.copyProperties(article, item);
            item.setArticleId(article.getId());
            rows.add(item);
        }
        result.setRows(rows);
        return result;
    }
}
