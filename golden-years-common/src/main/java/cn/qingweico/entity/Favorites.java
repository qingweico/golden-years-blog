package cn.qingweico.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import cn.qingweico.enums.FavoritesType;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 收藏夹
 *
 * @author zqw
 * @date 2022/4/15
 */
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Accessors(chain = true)
@TableName(value = "gy_collect", excludeProperty = {"createBy", "updateBy"})
public class Favorites extends BaseEntity {

    /**
     * 收藏夹名称
     */
    private String name;

    /**
     * 所属用户id
     */
    private String userId;

    /**
     * 收藏夹中包含的文章id
     */
    private String articles;

    /**
     * 收藏夹描述
     */
    private String description;

    /**
     * 收藏夹是否公开 {@link FavoritesType}
     */
    private Integer open;
}
