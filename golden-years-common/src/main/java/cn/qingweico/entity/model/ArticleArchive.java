package cn.qingweico.entity.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author zqw
 * @date 2022/4/2
 */
@Data
public class ArticleArchive {
    private String articleId;
    private String categoryId;
    private String title;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
