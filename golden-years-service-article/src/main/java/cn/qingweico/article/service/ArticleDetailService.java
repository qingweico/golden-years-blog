package cn.qingweico.article.service;

import cn.qingweico.entity.Favorites;
import cn.qingweico.entity.model.CollectArticle;
import cn.qingweico.entity.model.MineFavorites;
import cn.qingweico.util.PagedResult;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author zqw
 * @date 2022/4/16
 */
public interface ArticleDetailService {
    /**
     * 收藏文章
     *
     * @param collectArticle {@link CollectArticle}
     */
    void collectArticle(CollectArticle collectArticle);

    /**
     * 取消收藏文章
     *
     * @param collectArticle {@link CollectArticle}
     * @return 取消收藏是否成功
     */
    boolean cancelCollectArticle(CollectArticle collectArticle);

    boolean isArticleCollected(String userId, String articleId);

    int countArticleCollectors(String articleId);

    Map<String, Integer> countArticleCollectors(Collection<String> articleIds);

    /**
     * 创建收藏夹
     *
     * @param favorites {@link Favorites}
     */
    void createFavorites(Favorites favorites);

    /**
     * 根据用户id获取我的收藏夹
     *
     * @param userId 用户id
     * @param articleId 查询各收藏夹中这篇文章的收藏状态
     * @return List<MineFavorites>
     */
    List<MineFavorites> getFavoritesByUserId(String userId, String articleId);

    PagedResult getFavoriteArticles(String userId, String favoritesId, int page, int pageSize);

    /**
     * 修改收藏夹信息
     *
     * @param favorites {@link Favorites}
     */
    void editFavorites(Favorites favorites);

    /**
     * 删除收藏夹
     *
     * @param collectArticle {@link CollectArticle}
     */
    void deleteFavorites(CollectArticle collectArticle);
}
