package cn.qingweico.article.mapper;

import cn.qingweico.entity.Article;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @author zqw
 * @date 2021/9/11
 */
@Repository
public interface ArticleMapper extends BaseMapper<Article> {

    @Select("SELECT author_id FROM gy_article WHERE id = #{id} "
            + "AND status = 2 AND is_delete = 0 AND is_appoint = 0 FOR UPDATE")
    String lockPublicArticleOwner(@Param("id") String id);

    /**
     * 定时发布文章(采用定时任务)
     */
    List<String> findDueArticleIds();

    int publishIfDue(@Param("id") String id);


    /**
     * 获取归档时间列表
     *
     * @param userId 用户id
     * @return List<String>
     */
    List<String> queryArchiveTimeList(@Param("userId") String userId);

    /**
     * 通过标签获取博客数量
     *
     * @return [{tagName: articleCount}]
     */
    @Select("SELECT tags, COUNT(tags) as count FROM gy_article where status = 2 GROUP BY tags")
    List<Map<String, Object>> getBlogCountByTag();

    /**
     * 获取一年内的文章贡献数
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return List<Map < String, Object>>
     */
    @Select("SELECT DISTINCT DATE_FORMAT(create_time, '%Y-%m-%d') DATE, COUNT(id) COUNT FROM gy_article " +
            "WHERE 1=1 && status = 2 && create_time >= #{startTime} && create_time < #{endTime} " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d')")
    List<Map<String, Object>> getBlogContributeCount(@Param("startTime") String startTime, @Param("endTime") String endTime);
}
