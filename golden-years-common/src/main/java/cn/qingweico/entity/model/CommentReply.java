package cn.qingweico.entity.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * @author zqw
 * @date 2021/9/13
 */
@Data
public class CommentReply {
    @NotBlank
    private String articleId;
    @NotBlank
    private String userId;
    private Integer likes;
    private String content;
    @Size(max = 255, message = "评论图片地址过长")
    private String imgSrc;
    private String parent;
}
