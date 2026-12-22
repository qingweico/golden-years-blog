package cn.qingweico.article.service;

import cn.qingweico.enums.ArticleHistoryDeleteType;
import cn.qingweico.util.PagedResult;

/**
 * @author zqw
 * @date 2022/5/6
 */
public interface ArticleHistoryService {

    /**
     * 获取用户的文章浏览历史
     *
     * @param userId   用户id
     * @param pageNum  起始分页
     * @param pageSize 每页的数量
     * @return 浏览历史分页
     */
    PagedResult getHistoryList(String userId, Integer pageNum, Integer pageSize);


    /**
     * 用户浏览文章, 增加一条浏览记录
     *
     * @param userId    用户id
     * @param articleId 文章id
     */
    void addHistory(String userId, String articleId);


    /**
     * 用户删除文章浏览历史
     *
     * @param userId      用户id
     * @param deleteModel {@code Integer} 为null 则删除全部 否则 {@link ArticleHistoryDeleteType}
     */
    void deleteHistory(String userId, Integer deleteModel);


}
