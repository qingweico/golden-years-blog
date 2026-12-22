package cn.qingweico.files.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FileRecord {
    private String id;
    private String originalName;
    private String extension;
    private String contentType;
    private long sizeBytes;
    private String storage;
    @JsonIgnore
    private String objectKey;
    private String purpose;
    private boolean publicAccess;
    private String status;
    private String createdBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
