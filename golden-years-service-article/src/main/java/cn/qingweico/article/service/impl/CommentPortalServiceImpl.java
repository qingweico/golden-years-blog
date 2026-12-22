package cn.qingweico.article.service.impl;

import cn.qingweico.entity.Comments;
import cn.qingweico.entity.model.ArticleDetail;
import cn.qingweico.entity.model.CommentReply;
import cn.qingweico.entity.model.CommentsTree;
import cn.qingweico.exception.GraceException;
import cn.qingweico.global.SysConst;
import cn.qingweico.global.RedisConst;
import cn.qingweico.core.service.BaseService;
import cn.qingweico.article.mapper.CommentsMapper;
import cn.qingweico.article.service.ArticlePortalService;
import cn.qingweico.article.service.CommentPortalService;
import cn.qingweico.article.service.CommentLikes;
import cn.qingweico.article.inbox.InboxService;
import cn.qingweico.result.Response;
import cn.qingweico.util.ArticleImages;
import cn.qingweico.util.DateUtils;
import cn.qingweico.util.PagedResult;
import cn.qingweico.util.RedisCache;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;

import java.util.*;

/**
 * @author zqw
 * @date 2021/9/13
 */
@Service
public class CommentPortalServiceImpl extends BaseService implements CommentPortalService {


    @Resource
    private CommentsMapper commentsMapper;

    @Resource
    private CommentLikes commentLikes;
    @Resource
    private InboxService inbox;

    @Resource
    private ArticlePortalService articlePortalService;

    @Resource
    private RedisCache redisCache;

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void publishComment(CommentReply commentReply) {
        String articleId = commentReply.getArticleId();
        String userId = commentReply.getUserId();
        String content = Objects.toString(commentReply.getContent(), "");
        String imgSrc = commentReply.getImgSrc();
        String pid = commentReply.getParent();
        ArticleDetail articleDetail = articlePortalService.queryDetail(articleId);
        if (articleDetail == null) {
            GraceException.error(Response.ARTICLE_NOT_EXIST);
        }
        if (imgSrc == null || imgSrc.isBlank()) {
            imgSrc = null;
            if (content.isBlank()) GraceException.error(Response.REQUEST_PARAM_ERROR);
        } else {
            String id = imgSrc.substring(imgSrc.lastIndexOf('/') + 1);
            if (!id.matches("[0-9]{1,32}")) GraceException.error(Response.COMMENT_IMAGE_INVALID);
            String base = commentsMapper.lockCommentImageBaseUrl(id, userId);
            if (base == null || base.isBlank() || !imgSrc.equals(ArticleImages.mediaUrl(base, id))) {
                GraceException.error(Response.COMMENT_IMAGE_INVALID);
            }
        }
        boolean reply = pid != null && !pid.isEmpty() && !"0".equals(pid);
        String recipient = articleDetail.getAuthorId();
        if (reply) {
            Comments parent = commentsMapper.lockPublicComment(pid);
            if (parent == null || !articleId.equals(parent.getArticleId())) {
                GraceException.error(Response.REQUEST_PARAM_ERROR);
            }
            recipient = parent.getUserId();
        }

        Comments comments = new Comments();
        comments.setAuthorId(articleDetail.getAuthorId());
        comments.setArticleId(articleId);
        comments.setUserId(userId);
        comments.setLikes(0);
        comments.setContent(content);
        comments.setImgSrc(imgSrc);
        comments.setParentId(reply ? pid : "0");
        comments.setCreateTime(DateUtils.nowDateTime());
        if (commentsMapper.insert(comments) > 0) {
            inbox.commentPublished(recipient, userId, articleId, comments.getId(), reply, content);
            // 评论数累加
            redisCache.increment(RedisConst.REDIS_ARTICLE_COMMENT_COUNTS + SysConst.SYMBOL_COLON + articleId, 1);
        } else {
            GraceException.error(Response.SYSTEM_OPERATION_ERROR);
        }
    }

    @Override
    public PagedResult queryArticleComments(String articleId,
                                            String viewerId,
                                            Integer page,
                                            Integer pageSize,
                                            String focus) {
        List<CommentsTree> comments = commentsMapper.queryArticleCommentList(articleId, viewerId);
        Map<String, CommentsTree> byId = new HashMap<>();
        for (CommentsTree comment : comments) {
            commentLikes.populate(comment, viewerId);
            byId.put(comment.getCommentId(), comment);
        }

        List<CommentsTree> roots = new ArrayList<>();
        Map<String, List<CommentsTree>> children = new HashMap<>();
        for (CommentsTree comment : comments) {
            CommentsTree parent = byId.get(comment.getParentId());
            if (parent == null || parent == comment || "0".equals(comment.getParentId())) {
                roots.add(comment);
            } else {
                comment.setReply(parent.getVisitor());
                children.computeIfAbsent(parent.getCommentId(), id -> new ArrayList<>()).add(comment);
            }
        }

        int size = Math.min(pageSize, 100);
        long totalPages = (roots.size() + (long) size - 1) / size;
        int currentPage = (int) Math.min(page, Math.max(1, totalPages));
        if (focus != null) {
            CommentsTree match = byId.get(focus);
            Set<String> visited = new HashSet<>();
            while (match != null && visited.add(match.getCommentId())) {
                CommentsTree parent = byId.get(match.getParentId());
                if (parent == null || parent == match || "0".equals(match.getParentId())) {
                    int index = roots.indexOf(match);
                    if (index >= 0) {
                        currentPage = index / size + 1;
                    }
                    break;
                }
                match = parent;
            }
        }
        int start = (currentPage - 1) * size;
        int end = (int) Math.min(start + (long) size, roots.size());
        List<CommentsTree> rows = roots.subList(start, end);
        for (CommentsTree root : rows) {
            // The portal displays replies in a single list under each top-level comment.
            Deque<CommentsTree> pending = new ArrayDeque<>();
            pending.addAll(children.getOrDefault(root.getCommentId(), Collections.emptyList()));
            while (!pending.isEmpty()) {
                CommentsTree reply = pending.removeFirst();
                root.getChildrenComments().add(reply);
                pending.addAll(children.getOrDefault(reply.getCommentId(), Collections.emptyList()));
            }
        }

        PagedResult result = new PagedResult();
        result.setRows(rows);
        result.setCurrentPage(currentPage);
        result.setTotalNumber(roots.size());
        result.setTotalPage(totalPages);
        return result;
    }

    @Override
    public PagedResult queryUserComments(String authorId,
                                         Integer page,
                                         Integer pageSize) {
        LambdaQueryWrapper<Comments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comments::getAuthorId, authorId)
                .orderByDesc(Comments::getCreateTime, Comments::getId);
        return queryPage(commentsMapper, wrapper, page, pageSize);
    }

    @Override
    public boolean setLike(String commentId, String userId, boolean liked) {
        return commentLikes.setLike(commentId, userId, liked);
    }

    @Override
    public boolean delete(String commentId, String userId) {
        Comments comment = commentsMapper.selectById(commentId);
        if (comment == null) {
            return false;
        }
        LambdaQueryWrapper<Comments> query = new LambdaQueryWrapper<>();
        query.eq(Comments::getId, commentId)
                .and(owner -> owner.eq(Comments::getUserId, userId).or().eq(Comments::getAuthorId, userId));
        if (commentsMapper.delete(query) != 1) {
            return false;
        }
        String countKey = RedisConst.REDIS_ARTICLE_COMMENT_COUNTS + SysConst.SYMBOL_COLON + comment.getArticleId();
        String cachedCount = redisCache.get(countKey);
        if (cachedCount != null && Long.parseLong(cachedCount) > 0) {
            redisCache.increment(countKey, -1);
        }
        return true;
    }
}
