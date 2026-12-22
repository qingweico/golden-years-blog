package cn.qingweico.article.service.impl;

import cn.qingweico.article.mapper.ArticleMapper;
import cn.qingweico.article.mapper.HistoryMapper;
import cn.qingweico.article.service.ArticleDetailService;
import cn.qingweico.article.service.ArticleHistoryService;
import cn.qingweico.core.service.BaseService;
import cn.qingweico.entity.Article;
import cn.qingweico.entity.History;
import cn.qingweico.entity.model.ArticleHistory;
import cn.qingweico.entity.model.UserBasicInfo;
import cn.qingweico.enums.ArticleHistoryDeleteType;
import cn.qingweico.enums.ArticleReviewStatus;
import cn.qingweico.enums.YesOrNo;
import cn.qingweico.exception.GraceException;
import cn.qingweico.result.Response;
import cn.qingweico.util.DateUtils;
import cn.qingweico.util.PagedResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zqw
 * @date 2022/5/6
 */
@Service
public class ArticleHistoryServiceImpl extends BaseService implements ArticleHistoryService {

    @Resource
    private HistoryMapper historyMapper;
    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private GenericUserChannel userChannel;

    @Resource
    private ArticleDetailService articleDetailService;

    @Override
    public PagedResult getHistoryList(String userId, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<History> query = new LambdaQueryWrapper<History>()
                .eq(History::getUserId, userId)
                .orderByDesc(History::getCreateTime, History::getId);
        PagedResult page = queryPage(historyMapper, query, pageNum, pageSize);
        if (page.getRows().isEmpty()) {
            return page;
        }

        List<History> records = page.getRows().stream().map(History.class::cast).collect(Collectors.toList());
        Set<String> articleIds = records.stream().map(History::getArticleId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, Article> articles = new HashMap<>();
        if (!articleIds.isEmpty()) {
            LambdaQueryWrapper<Article> articlesQuery = publishedArticles()
                    .in(Article::getId, articleIds)
                    .select(Article::getId, Article::getTitle, Article::getAuthorId, Article::getReadCounts,
                            Article::getStarCounts, Article::getCommentCounts);
            for (Article article : articleMapper.selectList(articlesQuery)) {
                articles.put(article.getId(), article);
            }
        }
        Map<String, Integer> collectorCounts = articleDetailService.countArticleCollectors(articles.keySet());

        Map<String, UserBasicInfo> users = new HashMap<>();
        UserBasicInfo viewer = users.computeIfAbsent(userId, userChannel::getUserBasicInfoClient);
        List<ArticleHistory> rows = new ArrayList<>(records.size());
        for (History record : records) {
            ArticleHistory row = new ArticleHistory();
            row.setId(record.getId());
            row.setArticleId(record.getArticleId());
            row.setUserId(record.getUserId());
            row.setUsername(viewer == null ? null : viewer.getNickname());
            row.setBrowseTime(record.getCreateTime());
            Article article = articles.get(record.getArticleId());
            if (article != null) {
                row.setArticleName(article.getTitle());
                row.setArticleAuthorId(article.getAuthorId());
                row.setArticleReadCounts(article.getReadCounts());
                row.setArticleCollectCounts(collectorCounts.getOrDefault(article.getId(), 0));
                row.setArticleStarCounts(article.getStarCounts());
                row.setArticleCommentCounts(article.getCommentCounts());
                if (StringUtils.isNotBlank(article.getAuthorId())) {
                    UserBasicInfo author = users.computeIfAbsent(article.getAuthorId(), userChannel::getUserBasicInfoClient);
                    if (author != null) {
                        row.setArticleAuthorName(author.getNickname());
                        row.setArticleAuthorFace(author.getFace());
                    }
                }
            }
            rows.add(row);
        }
        page.setRows(rows);
        return page;
    }

    @Override
    public void addHistory(String userId, String articleId) {
        if (articleMapper.selectCount(publishedArticles().eq(Article::getId, articleId)) == 0) {
            GraceException.error(Response.ARTICLE_NOT_EXIST);
        }
        History visit = new History();
        visit.setId(IdWorker.getIdStr());
        visit.setUserId(userId);
        visit.setArticleId(articleId);
        visit.setCreateTime(DateUtils.nowDateTime());
        historyMapper.upsertVisit(visit);
    }

    @Override
    public void deleteHistory(String userId, Integer deleteModel) {
        LambdaQueryWrapper<History> lwq = new LambdaQueryWrapper<>();
        lwq.eq(History::getUserId, userId);
        if (deleteModel != null) {
            Calendar c = Calendar.getInstance();
            c.setTime(new Date());
            // 清理一个小时内文章浏览记录
            if (ArticleHistoryDeleteType.PAST_AN_HOUR.getVal().equals(deleteModel)) {
                c.add(Calendar.HOUR_OF_DAY, -1);
            } else if (ArticleHistoryDeleteType.PAST_AN_DAY.getVal().equals(deleteModel)) {
                // 清理一天内文章浏览记录
                c.add(Calendar.DAY_OF_WEEK, -1);
            } else if (ArticleHistoryDeleteType.PAST_THREE_DAY.getVal().equals(deleteModel)) {
                // 清理三天内文章浏览记录
                c.add(Calendar.DAY_OF_WEEK, -3);
            } else if (ArticleHistoryDeleteType.PAST_AN_WEEK.getVal().equals(deleteModel)) {
                // 清理一周内文章浏览记录
                c.add(Calendar.DAY_OF_WEEK, -7);
            }
            lwq.ge(History::getCreateTime, c.getTime());
        }
        historyMapper.delete(lwq);
    }

    private LambdaQueryWrapper<Article> publishedArticles() {
        return new LambdaQueryWrapper<Article>()
                .eq(Article::getIsDelete, YesOrNo.NO.getVal())
                .eq(Article::getIsAppoint, YesOrNo.NO.getVal())
                .eq(Article::getArticleStatus, ArticleReviewStatus.APPROVED.getVal());
    }
}
