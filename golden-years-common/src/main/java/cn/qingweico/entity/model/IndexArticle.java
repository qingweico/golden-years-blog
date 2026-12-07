package cn.qingweico.entity.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author zqw
 * @date 2021/9/12
 */
@Data
public class IndexArticle {
    private String id;
    private String title;
    private String categoryId;
    private String articleCover;
    private Integer readCounts;
    private Integer collectCounts;
    private Integer commentCounts;
    private Integer starCounts;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    private String summary;
    private UserBasicInfo authorVO;
}
