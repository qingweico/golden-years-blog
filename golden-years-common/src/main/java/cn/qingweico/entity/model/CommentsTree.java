package cn.qingweico.entity.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author zqw
 * @date 2021/9/14
 */
@Data
public class CommentsTree {
    private String commentId;
    @JsonIgnore
    private String parentId;
    private String content;
    private String imgSrc;
    private boolean liked;
    private boolean mine;
    private Integer likes;
    private List<CommentsTree> childrenComments = new ArrayList<>();
    private Visitor visitor;
    private Visitor reply;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date createAt;

    @Data
    public static class Visitor {
        private String name;
        private String avatar;
        private boolean author;
    }
}
