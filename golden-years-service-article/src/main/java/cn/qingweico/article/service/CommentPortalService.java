package cn.qingweico.article.service;

import cn.qingweico.entity.model.CommentReply;
import cn.qingweico.util.PagedResult;

/**
 * 主页评论服务
 *
 * @author zqw
 * @date 2021/9/13
 */
public interface CommentPortalService {

    /**
     * 发表评论
     *
     * @param commentReply {@link CommentReply}
     */
    void publishComment(CommentReply commentReply);


    /**
     * 查询文章的评论列表
     *
     * @param articleId 文章id
     * @param page      分页起始
     * @param pageSize  每页显示的数目
     * @return PagedGridResult
     */
    PagedResult queryArticleComments(String articleId,
                                     String viewerId,
                                     Integer page,
                                     Integer pageSize,
                                     String focus);

    /**
     * 查询作者文章下所有的评论
     *
     * @param authorId 作家id
     * @param page   分页起始
     * @param pageSize 每页显示的数目
     * @return PagedGridResult
     */
    PagedResult queryUserComments(String authorId,
                                  Integer page,
                                  Integer pageSize);

    /**
     * 作者删除评论
     *
     * @param commentId 评论id
     */

    boolean setLike(String commentId, String userId, boolean liked);

    boolean delete(String commentId, String userId);


}
