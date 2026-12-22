package cn.qingweico.admin.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

public interface FriendLinkMapper {
    @Select("SELECT id, link_name AS linkName, link_url AS linkUrl FROM gy_friend_link "
            + "WHERE delete_flag = 0 AND (link_url LIKE 'http://%' OR link_url LIKE 'https://%') "
            + "ORDER BY id")
    List<Map<String, Object>> selectPortalLinks();

    @Select("SELECT id, link_name AS linkName, link_url AS linkUrl FROM gy_friend_link WHERE delete_flag = 0 ORDER BY id DESC")
    List<Map<String, Object>> selectActiveLinks();

    @Insert("INSERT INTO gy_friend_link (id, link_name, link_url) VALUES (#{id}, #{name}, #{url})")
    int insert(@Param("id") String id, @Param("name") String name, @Param("url") String url);

    @Update("UPDATE gy_friend_link SET link_name = #{name}, link_url = #{url} WHERE id = #{id} AND delete_flag = 0")
    int update(@Param("id") String id, @Param("name") String name, @Param("url") String url);

    @Update("UPDATE gy_friend_link SET delete_flag = 1 WHERE id = #{id} AND delete_flag = 0")
    int softDelete(@Param("id") String id);
}
