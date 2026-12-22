package cn.qingweico.article.mapper;

import cn.qingweico.entity.Category;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @author zqw
 * @date 2021/10/21
 */
@Repository
public interface CategoryMapper extends BaseMapper<Category> {

    @Select("SELECT c.id, c.name, c.description, c.status, "
            + "COALESCE(a.article_count, 0) AS eachCategoryArticleCount "
            + "FROM gy_category c "
            + "LEFT JOIN (SELECT category_id, COUNT(*) AS article_count "
            + "FROM gy_article GROUP BY category_id) a ON c.id = CAST(a.category_id AS CHAR) "
            + "ORDER BY c.id")
    List<Map<String, Object>> selectWithArticleCounts();
}
