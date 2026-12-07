package cn.qingweico.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.Id;

/**
 * @author zqw
 * @date 2026/11/28
 */
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("gy_tag")
@Accessors(chain = true)
public class Tag extends BaseEntity {
    /**
     * 标签名称
     */
    private String name;
    /**
     * 标签状态
     */
    @TableField("available")
    private Integer status;

    /**
     * 个人自定义标签 - 标签用户id标识
     */
    private String userId;
    /**
     * 系统标签 - 默认为1; 否则为用户自定义标签(0)
     */
    private Integer sys;
}
