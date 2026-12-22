package cn.qingweico.article.service.impl;

import cn.qingweico.article.mapper.ArticleMapper;
import cn.qingweico.article.mapper.FavoritesMapper;
import cn.qingweico.article.service.ArticleDetailService;
import cn.qingweico.entity.Article;
import cn.qingweico.entity.Favorites;
import cn.qingweico.entity.model.CollectArticle;
import cn.qingweico.entity.model.FavoriteArticle;
import cn.qingweico.entity.model.MineFavorites;
import cn.qingweico.enums.ArticleReviewStatus;
import cn.qingweico.enums.FavoritesType;
import cn.qingweico.enums.YesOrNo;
import cn.qingweico.exception.GraceException;
import cn.qingweico.result.Response;
import cn.qingweico.util.DateUtils;
import cn.qingweico.util.JsonUtils;
import cn.qingweico.util.PagedResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author zqw
 * @date 2022/4/16
 */
@Service
public class ArticleDetailServiceImpl implements ArticleDetailService {
    private static final Pattern STORED_ARTICLE_ID = Pattern.compile("\"(?:[^\"\\\\]|\\\\.)*\"");

    @Resource
    private FavoritesMapper favoritesMapper;
    @Resource
    private ArticleMapper articleMapper;

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void collectArticle(CollectArticle collectArticle) {
        Favorites favorites = lockOwnedFolder(collectArticle);
        Set<String> articleIds = readArticleIds(favorites.getArticles());
        if (articleIds.add(collectArticle.getArticleId())) {
            saveArticleIds(favorites.getId(), articleIds);
        }
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public boolean cancelCollectArticle(CollectArticle collectArticle) {
        Favorites favorites = lockOwnedFolder(collectArticle);
        Set<String> articleIds = readArticleIds(favorites.getArticles());
        if (!articleIds.remove(collectArticle.getArticleId())) {
            return false;
        }
        saveArticleIds(favorites.getId(), articleIds);
        return true;
    }

    @Override
    public boolean isArticleCollected(String userId, String articleId) {
        if (StringUtils.isAnyBlank(userId, articleId)) {
            return false;
        }
        LambdaQueryWrapper<Favorites> query = new LambdaQueryWrapper<Favorites>()
                .eq(Favorites::getUserId, userId)
                .apply("INSTR(articles, JSON_QUOTE({0})) > 0", articleId);
        return favoritesMapper.selectCount(query) > 0;
    }

    @Override
    public int countArticleCollectors(String articleId) {
        return favoritesMapper.countCollectorsByArticle(Collections.singletonList(articleId)).stream()
                .findFirst().map(Article::getCollectCounts).orElse(0);
    }

    @Override
    public Map<String, Integer> countArticleCollectors(Collection<String> articleIds) {
        if (articleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return favoritesMapper.countCollectorsByArticle(articleIds).stream()
                .collect(Collectors.toMap(Article::getId, Article::getCollectCounts));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void createFavorites(Favorites params) {
        Favorites favorites = Favorites.builder().build();
        String favoritesDesc = params.getDescription();
        if (StringUtils.isNotBlank(favoritesDesc)) {
            favorites.setDescription(params.getDescription());
        } else {
            favorites.setDescription("这是一个默认的收藏夹 在创建用户时创建的 默认是公开的");
        }
        favorites.setUserId(params.getUserId());
        String favoritesName = params.getName();
        if (StringUtils.isNotBlank(favoritesName)) {
            favorites.setName(favoritesName);
        } else {
            favorites.setName("默认收藏夹");
        }
        favorites.setArticles("[]");
        Integer isOpen = params.getOpen();
        if (isOpen == null) {
            favorites.setOpen(FavoritesType.PUBLIC.getVal());
        } else {
            favorites.setOpen(isOpen);
        }
        favorites.setCreateTime(DateUtils.nowDateTime());
        favorites.setUpdateTime(DateUtils.nowDateTime());
        favoritesMapper.insert(favorites);
    }

    @Override
    public List<MineFavorites> getFavoritesByUserId(String userId, String articleId) {
        LambdaQueryWrapper<Favorites> lwq = new LambdaQueryWrapper<>();
        lwq.eq(Favorites::getUserId, userId);
        List<MineFavorites> result = new ArrayList<>();
        for (Favorites favorites : favoritesMapper.selectList(lwq)) {
            Set<String> articleIds = readArticleIds(favorites.getArticles());
            MineFavorites item = new MineFavorites();
            BeanUtils.copyProperties(favorites, item);
            item.setInFavorites(articleIds.size());
            if (articleId != null) {
                item.setCollectedOrNot(articleIds.contains(articleId));
            }
            result.add(item);
        }
        return result;
    }

    @Override
    public PagedResult getFavoriteArticles(String userId, String favoritesId, int page, int pageSize) {
        Favorites folder = favoritesMapper.selectOne(new LambdaQueryWrapper<Favorites>()
                .eq(Favorites::getId, favoritesId)
                .eq(Favorites::getUserId, userId)
                .select(Favorites::getId, Favorites::getArticles));
        if (folder == null) {
            GraceException.error(Response.UNAUTHORIZED);
        }

        List<String> articleIds = new ArrayList<>(readArticleIds(folder.getArticles()));
        Collections.reverse(articleIds);
        int total = articleIds.size();
        int start = (int) Math.min((page - 1L) * pageSize, total);
        int end = (int) Math.min(start + (long) pageSize, total);
        List<String> pageIds = articleIds.subList(start, end);
        List<FavoriteArticle> rows = new ArrayList<>(pageIds.size());

        if (!pageIds.isEmpty()) {
            Map<String, Article> articles = articleMapper.selectList(new LambdaQueryWrapper<Article>()
                            .in(Article::getId, pageIds)
                            .eq(Article::getArticleStatus, ArticleReviewStatus.APPROVED.getVal())
                            .eq(Article::getIsDelete, YesOrNo.NO.getVal())
                            .eq(Article::getIsAppoint, YesOrNo.NO.getVal())
                            .select(Article::getId, Article::getTitle, Article::getSummary, Article::getCreateTime))
                    .stream().collect(Collectors.toMap(Article::getId, article -> article));
            for (String articleId : pageIds) {
                Article article = articles.get(articleId);
                rows.add(article == null
                        ? new FavoriteArticle(articleId, null, null, null, false)
                        : new FavoriteArticle(articleId, article.getTitle(), article.getSummary(), article.getCreateTime(), true));
            }
        }

        PagedResult result = new PagedResult();
        result.setCurrentPage(page);
        result.setTotalNumber(total);
        result.setTotalPage((total + pageSize - 1L) / pageSize);
        result.setRows(rows);
        return result;
    }

    @Override
    public void editFavorites(Favorites favorites) {
        if (favoritesMapper.updateById(favorites) < 0) {
            GraceException.error(Response.SYSTEM_OPERATION_ERROR);
        }
    }

    @Override
    public void deleteFavorites(CollectArticle collectArticle) {
        LambdaQueryWrapper<Favorites> query = new LambdaQueryWrapper<Favorites>()
                .eq(Favorites::getId, collectArticle.getFavoritesId())
                .eq(Favorites::getUserId, collectArticle.getUserId());
        if (favoritesMapper.delete(query) == 0) {
            GraceException.error(Response.SYSTEM_OPERATION_ERROR);
        }
    }

    private Favorites lockOwnedFolder(CollectArticle collectArticle) {
        if (StringUtils.isAnyBlank(collectArticle.getFavoritesId(), collectArticle.getUserId(),
                collectArticle.getArticleId())) {
            GraceException.error(Response.SYSTEM_OPERATION_ERROR);
        }
        Favorites favorites = favoritesMapper.selectOwnedFolderForUpdate(
                collectArticle.getFavoritesId(), collectArticle.getUserId());
        if (favorites == null) {
            GraceException.error(Response.SYSTEM_OPERATION_ERROR);
        }
        return favorites;
    }

    private void saveArticleIds(String favoritesId, Set<String> articleIds) {
        Favorites update = Favorites.builder().articles(JsonUtils.objectToJson(articleIds)).build();
        update.setId(favoritesId);
        update.setUpdateTime(DateUtils.nowDateTime());
        if (favoritesMapper.updateById(update) == 0) {
            GraceException.error(Response.SYSTEM_OPERATION_ERROR);
        }
    }

    private Set<String> readArticleIds(String articles) {
        Set<String> articleIds = new LinkedHashSet<>();
        // 旧收藏记录可能缺少数组开头的括号, 保留其中已经保存的文章 ID 
        Matcher matcher = STORED_ARTICLE_ID.matcher(StringUtils.defaultString(articles));
        while (matcher.find()) {
            String articleId = JsonUtils.jsonToPojo(matcher.group(), String.class);
            if (StringUtils.isNotBlank(articleId)) {
                articleIds.add(articleId);
            }
        }
        return articleIds;
    }
}
