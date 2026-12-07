package cn.qingweico.user.mapper;

import cn.qingweico.entity.Fans;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * @author zqw
 * @date 2021/9/16
 */
@Repository
public interface FansMapper extends BaseMapper<Fans> {
    @Select("SELECT COUNT(*) AS total, "
            + "COUNT(CASE WHEN u.sex = #{man} THEN 1 END) AS man, "
            + "COUNT(CASE WHEN u.sex = #{woman} THEN 1 END) AS woman "
            + "FROM gy_fans f LEFT JOIN gy_user u ON u.id = f.fan_id WHERE f.followed_id = #{authorId}")
    Map<String, Object> countBySex(@Param("authorId") String authorId,
                                   @Param("man") int man, @Param("woman") int woman);
}
