package cn.qingweico.entity.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Value;

import java.time.LocalDateTime;

@Value
public class FavoriteArticle {
    String id;
    String title;
    String summary;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createTime;
    boolean available;
}
