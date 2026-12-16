package cn.qingweico.article.mapper;

import cn.qingweico.entity.Comments;
import cn.qingweico.entity.model.CommentsTree;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @author zqw
 * @date 2021/9/13
 */
@Repository
public interface CommentsMapper extends BaseMapper<Comments> {

    @org.apache.ibatis.annotations.Select("SELECT c.id, c.user_id AS userId, u.nickname AS nickname, "
            + "c.article_id AS articleId, c.pid AS parentId, c.content, c.img_src AS imgSrc, c.create_time AS createTime "
            + "FROM gy_comment c LEFT JOIN gy_user u ON c.user_id COLLATE utf8mb4_bin = u.id COLLATE utf8mb4_bin "
            + "WHERE (#{nickname} = '' OR u.nickname LIKE CONCAT('%', #{nickname}, '%')) "
            + "ORDER BY c.create_time DESC, c.id DESC LIMIT #{offset}, #{size}")
    List<Map<String, Object>> listForAdmin(@Param("nickname") String nickname, @Param("offset") long offset,
                                           @Param("size") int size);

    @org.apache.ibatis.annotations.Select("SELECT COUNT(*) FROM gy_comment c "
            + "LEFT JOIN gy_user u ON c.user_id COLLATE utf8mb4_bin = u.id COLLATE utf8mb4_bin "
            + "WHERE (#{nickname} = '' OR u.nickname LIKE CONCAT('%', #{nickname}, '%'))")
    long countForAdmin(@Param("nickname") String nickname);

    List<CommentsTree> queryArticleCommentList(@Param("articleId") String articleId,
                                                @Param("viewerId") String viewerId);

    @Select("SELECT c.id, c.user_id AS userId, c.article_id AS articleId, c.content "
            + "FROM gy_comment c JOIN gy_article a ON a.id = c.article_id "
            + "WHERE c.id = #{id} AND a.status = 2 AND a.is_delete = 0 AND a.is_appoint = 0 FOR UPDATE")
    Comments lockPublicComment(@Param("id") String id);

    // 与文件删除互斥。只有当前用户上传成功的公开图片才能作为评论附件。
    @Select("""
            SELECT (SELECT t.public_base_url FROM gy_file_storage_type t WHERE t.code = f.storage)
            FROM gy_file_manage f
            WHERE f.id = #{id} AND f.created_by = CONCAT('user:', #{userId})
              AND f.status = 'ready' AND f.public_access = 1 AND f.purpose = 'article-image'
              AND f.content_type IN ('image/jpeg', 'image/png')
            FOR UPDATE
            """)
    String lockCommentImageBaseUrl(@Param("id") String fileId, @Param("userId") String userId);

    @Select("SELECT EXISTS(SELECT 1 FROM gy_comment_like WHERE comment_id = #{id} AND user_id = #{userId})")
    boolean hasLike(@Param("id") String id, @Param("userId") String userId);

    @Insert("INSERT INTO gy_comment_like (comment_id, user_id) VALUES (#{id}, #{userId})")
    void insertLike(@Param("id") String id, @Param("userId") String userId);

    @Delete("DELETE FROM gy_comment_like WHERE comment_id = #{id} AND user_id = #{userId}")
    void deleteLike(@Param("id") String id, @Param("userId") String userId);

    @Select("SELECT COALESCE(likes, 0) FROM gy_comment WHERE id = #{id}")
    Integer readLikes(@Param("id") String id);

    @Select("SELECT id FROM gy_comment WHERE id = #{id} FOR UPDATE")
    String lockComment(@Param("id") String id);

    @Update("UPDATE gy_comment SET likes = #{likes} WHERE id = #{id}")
    void saveLikes(@Param("id") String id, @Param("likes") int likes);
}
