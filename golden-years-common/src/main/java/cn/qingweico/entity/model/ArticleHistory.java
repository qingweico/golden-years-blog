package cn.qingweico.entity.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author zqw
 * @date 2023/9/27
 */
@Data
public class ArticleHistory {
    private String id;
    private String articleId;
    private String articleName;
    private String userId;
    private String username;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime browseTime;
    private String articleAuthorId;
    private String articleAuthorName;
    private String articleAuthorFace;
    private Integer articleReadCounts;
    private Integer articleCollectCounts;
    private Integer articleStarCounts;
    private Integer articleCommentCounts;
}
