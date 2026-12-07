package cn.qingweico.entity.model;


import lombok.Data;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * @author zqw
 * @date 2022/4/2
 */
@Data
public class ArticleClassify {
    private String articleId;
    private String title;
    private String categoryId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
