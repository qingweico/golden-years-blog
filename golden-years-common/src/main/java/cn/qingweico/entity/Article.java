package cn.qingweico.entity;

import com.baomidou.mybatisplus.annotation.TableField;

import com.baomidou.mybatisplus.annotation.TableName;

import cn.qingweico.enums.ArticleReviewStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * @author zqw
 * @date 2021/9/11
 */
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Accessors(chain = true)
@TableName(value = "gy_article", excludeProperty = {"createBy", "updateBy"})
public class Article extends BaseEntity {

    private static final long serialVersionUID = 6642236376138355674L;
    /**
     * 文章标题
     */
    private String title;
    /**
     * 文章内容
     */
    private String content;
    /**
     * 文章所属分类id
     */
    private String categoryId;

    /**
     * 文章类型; 1: 图文(1张封面), 2: 纯文字
     */
    @TableField("type")
    private Integer articleType;

    /**
     * 文章封面图
     */
    @TableField("cover")
    private String articleCover;

    /**
     * 是否是预约定时发布的文章; 1: 预约(定时)发布, 0: 即时发布(在预约时间到点的时候, 把1改为0, 则发布)
     */
    private Integer isAppoint;

    /** 作者选择的预约发布时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

    /**
     * 文章状态 {@link ArticleReviewStatus}
     * 1: 审核中(用户已提交)
     * 2: 审核通过(已发布)
     * 3: 审核未通过
     * 4: 文章撤回(已发布的情况下才能撤回和删除)
     */
    @TableField("status")
    private Integer articleStatus;

    /**
     * 文章作者id
     */
    private String authorId;

    /**
     * 文章概括
     */
    private String summary;

    /**
     * 文章标签
     */
    private String tags;

    /**
     * 用户累计点击阅读数(喜欢数)(点赞) - 放redis
     */
    private Integer readCounts;
    /**
     * 文章收藏量 - 放redis
     */
    private Integer collectCounts;
    /**
     * 文章评论总数; 评论防刷, 距离上次评论需要间隔时间控制数秒 - 放redis
     */
    private Integer commentCounts;
    /**
     * 文章点赞数; - 放redis
     */
    private Integer starCounts;
    /**
     * 逻辑删除状态; 1: 非物理删除; 0: 未删除
     */
    private Integer isDelete;

    /**
     * 文章的影响力
     */
    private Integer influence;
}
