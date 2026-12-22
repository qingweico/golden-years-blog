package cn.qingweico.article.service.impl;

import cn.qingweico.article.mapper.ArticleMapper;
import cn.qingweico.article.service.ArticleDetailCache;
import cn.qingweico.article.service.ArticleService;
import cn.qingweico.article.service.TagService;
import cn.qingweico.article.task.ArticlePublicationScheduled;
import cn.qingweico.core.service.BaseService;
import cn.qingweico.entity.Article;
import cn.qingweico.entity.Tag;
import cn.qingweico.entity.model.NewArticleBO;
import cn.qingweico.enums.ArticleAppointType;
import cn.qingweico.enums.ArticleReviewStatus;
import cn.qingweico.enums.YesOrNo;
import cn.qingweico.exception.GraceException;
import cn.qingweico.global.RedisConst;
import cn.qingweico.result.Response;
import cn.qingweico.util.DateUtils;
import cn.qingweico.util.JsonUtils;
import cn.qingweico.util.PagedResult;
import cn.qingweico.core.utils.RedisUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * @author zqw
 * @date 2021/9/11
 */
@Service
public class ArticleServiceImpl extends BaseService implements ArticleService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private ArticleDetailCache detailCache;

    @Resource
    private TagService tagService;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private ApplicationEventPublisher events;


    private static final Integer ARTICLE_SUMMARY = 200;

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void createArticle(NewArticleBO newArticleBO) {

        Article article = new Article();
        // 文章概要
        String summary = getArticleSummary(newArticleBO.getContent());
        BeanUtils.copyProperties(newArticleBO, article);
        article.setCategoryId(newArticleBO.getCategoryId());
        article.setArticleStatus(ArticleReviewStatus.REVIEWING.getVal());
        article.setCommentCounts(0);
        article.setStarCounts(0);
        article.setTags(serializeTags(newArticleBO));
        article.setReadCounts(0);
        article.setCollectCounts(0);
        article.setIsDelete(YesOrNo.NO.getVal());
        article.setSummary(summary);
        article.setInfluence(0);
        article.setCreateTime(DateUtils.nowDateTime());
        article.setUpdateTime(DateUtils.nowDateTime());
        if (ArticleAppointType.IMMEDIATELY.getVal().equals(article.getIsAppoint())) {
            article.setPublishTime(null);
        }

        int res = articleMapper.insert(article);
        if (res != 1) {
            GraceException.error(Response.ARTICLE_CREATE_ERROR);
        }
        updateArticleStatus(article.getId(), ArticleReviewStatus.REVIEWING.getVal());
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void timedPublishArticle() {
        for (String articleId : articleMapper.findDueArticleIds()) {
            timelyPublishArticle(articleId);
        }
    }


    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void timelyPublishArticle(String articleId) {
        if (articleMapper.publishIfDue(articleId) > 0) {
            detailCache.invalidateAfterCommit(articleId);
        }
    }

    @Override
    public PagedResult queryUserArticles(String userId,
                                         String keyword,
                                         String categoryId,
                                         Integer status,
                                         Date startDate,
                                         Date endDate,
                                         Integer page,
                                         Integer pageSize) {

        LambdaQueryWrapper<Article> lambdaQueryWrapper = conditionalQueryArticle(userId, keyword, categoryId, status
                , YesOrNo.NO.getVal(), startDate, null);
        if (endDate != null) {
            lambdaQueryWrapper.lt(Article::getCreateTime, DateUtils.dateIncreaseByDay(endDate, 1));
        }
        return queryPage(articleMapper, lambdaQueryWrapper, page, pageSize);
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void updateArticleStatus(String articleId, Integer pendingStatus) {
        Article article = new Article();
        article.setId(articleId);
        article.setArticleStatus(pendingStatus);
        updateAndInvalidateDetail(article);
        // 逾期的预约在审核事务内发布, 未来的预约在事务提交后入队
        if (ArticleReviewStatus.APPROVED.getVal().equals(pendingStatus)) {
            Article result = articleMapper.selectById(articleId);
            if (result == null) {
                return;
            }
            if (ArticleAppointType.TIMING.getVal().equals(result.getIsAppoint())) {
                if (YesOrNo.NO.getVal().equals(result.getIsDelete()) && result.getPublishTime() != null
                        && articleMapper.publishIfDue(articleId) == 0) {
                    events.publishEvent(new ArticlePublicationScheduled(articleId, result.getPublishTime()));
                }
            } else {
                // 更新主站带有文章数量的文展类别
                String key = RedisConst.REDIS_ARTICLE_CATEGORY_WITH_ARTICLE_COUNT;
                redisUtil.clearCache(key);
            }
        }
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void updateArticle(NewArticleBO newArticleBO) {
        Article article = new Article();
        article.setId(newArticleBO.getArticleId());
        article.setUpdateTime(DateUtils.nowDateTime());
        // 内容编辑不能覆盖调度任务刚更新的预约标记或审核状态
        BeanUtils.copyProperties(newArticleBO, article, "isAppoint", "publishTime", "articleStatus");
        if (newArticleBO.getTags() != null) {
            article.setTags(serializeTags(newArticleBO));
        }
        // 假如文章的状态为未通过或者为已撤回, 则修改文章后文章的状态变为审核中
        if (ArticleReviewStatus.FAILED.getVal().equals(newArticleBO.getArticleStatus()) ||
                ArticleReviewStatus.WITHDRAW.getVal().equals(newArticleBO.getArticleStatus()
                )) {
            article.setArticleStatus(ArticleReviewStatus.REVIEWING.getVal());
        }
        updateAndInvalidateDetail(article);
    }

    private int updateAndInvalidateDetail(Article article) {
        int affected = articleMapper.updateById(article);
        if (affected > 0) {
            detailCache.invalidateAfterCommit(article.getId());
        }
        return affected;
    }

    private String serializeTags(NewArticleBO article) {
        List<Tag> tags = article.getTags();
        if (tags == null) {
            return JsonUtils.objectToJson(Collections.emptyList());
        }
        Set<String> ids = new LinkedHashSet<>();
        for (Tag tag : tags) {
            if (tag == null) {
                continue;
            }
            if (StringUtils.isNotBlank(tag.getId())) {
                ids.add(tag.getId());
            } else if (StringUtils.isNotBlank(tag.getName())) {
                ids.add(tagService.addPersonalTag(tag, article.getAuthorId()));
            }
        }
        return JsonUtils.objectToJson(ids);
    }

    @Override
    public PagedResult query(String keyword,
                             Integer status,
                             String categoryId,
                             String tagId,
                             Integer deleteStatus,
                             Date startDateStr,
                             Date endDateStr,
                             Integer page,
                             Integer pageSize) {
        LambdaQueryWrapper<Article> lambdaQueryWrapper = conditionalQueryArticle(null, null, categoryId, status
                , deleteStatus, startDateStr, endDateStr);
        if (StringUtils.isNotBlank(keyword)) {
            lambdaQueryWrapper.like(Article::getTitle, keyword);
        }
        if (StringUtils.isNotBlank(tagId)) {
            lambdaQueryWrapper.apply("JSON_CONTAINS(tags, JSON_QUOTE({0}))", tagId);
        }
        return queryPage(articleMapper, lambdaQueryWrapper, page, pageSize);
    }

    private LambdaQueryWrapper<Article> conditionalQueryArticle(String userId,
                                                                String keyword,
                                                                String categoryId,
                                                                Integer status,
                                                                Integer deleteStatus,
                                                                Date startDate,
                                                                Date endDate) {
        LambdaQueryWrapper<Article> lwq = new LambdaQueryWrapper<>();
        lwq.orderByDesc(Article::getCreateTime);
        if (StringUtils.isNotEmpty(userId)) {
            lwq.eq(Article::getAuthorId, userId);
        }
        if (StringUtils.isNotEmpty(keyword)) {
            lwq.like(Article::getTitle, keyword);
        }

        if (ArticleReviewStatus.isValidArticleStatus(status)) {
            lwq.eq(Article::getArticleStatus, status);
        }
        if (StringUtils.isNotEmpty(categoryId)) {
            lwq.eq(Article::getCategoryId, categoryId);
        }
        if (deleteStatus != null) {
            lwq.eq(Article::getIsDelete, deleteStatus);
        }
        if (startDate != null) {
            lwq.ge(Article::getCreateTime, startDate);
        }
        if (endDate != null) {
            lwq.le(Article::getCreateTime, endDate);
        }
        return lwq;

    }

    @Override
    public void deleteArticle(String articleId) {
        if (articleMapper.deleteById(articleId) > 0) {
            detailCache.invalidateAfterCommit(articleId);
        }
    }

    @Override
    public void reReview(String articleId) {
        Article article = new Article();
        article.setId(articleId);
        article.setArticleStatus(ArticleReviewStatus.REVIEWING.getVal());
        updateAndInvalidateDetail(article);
    }

    @Override
    public void withdrawDelete(String articleId) {
        Article article = new Article();
        article.setId(articleId);
        article.setIsDelete(YesOrNo.NO.getVal());
        updateAndInvalidateDetail(article);
    }

    @Override
    public void deleteArticle(String userId, String articleId) {
        Article article = new Article();
        article.setId(articleId);
        article.setIsDelete(YesOrNo.YES.getVal());
        updateAndInvalidateDetail(article);
    }


    @Override
    public void withdrawArticle(String userId, String articleId) {
        Article article = new Article();
        article.setId(articleId);
        article.setArticleStatus(ArticleReviewStatus.WITHDRAW.getVal());
        updateAndInvalidateDetail(article);

    }

    private String filterHtmlTag(String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        //过滤html标签
        html = html.replaceAll("<[\\s\\S]*?>", "");
        html = html.replaceAll(" ", "");
        //过滤空格, 并保留一个空格
        html = html.replaceAll("\\s+", " ");

        return html;
    }

    private String getArticleSummary(String htmlContent) {
        String summary;
        String contentText = filterHtmlTag(htmlContent);
        if (contentText.length() <= ARTICLE_SUMMARY) {
            summary = contentText;
        } else {
            summary = contentText.substring(0, ARTICLE_SUMMARY);
        }
        return summary;
    }
}
