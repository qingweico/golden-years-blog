package cn.qingweico.article.mapper;

import cn.qingweico.entity.Article;
import cn.qingweico.entity.Favorites;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/**
 * @author zqw
 * @date 2022/4/16
 */
@Repository
public interface FavoritesMapper extends BaseMapper<Favorites> {
    Favorites selectOwnedFolderForUpdate(@Param("favoritesId") String favoritesId, @Param("userId") String userId);

    List<Article> countCollectorsByArticle(@Param("articleIds") Collection<String> articleIds);
}
