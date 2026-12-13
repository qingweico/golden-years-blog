package cn.qingweico.files.model;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.util.List;

@Value
public class FileUploadOptions {
    List<StorageOption> storages;
    String defaultStorage;
    boolean enabled;
    Long minSizeKb;
    Long maxSizeKb;
    List<String> allowedSuffixes;

    @Getter
    @Setter
    public static class StorageOption {
        private String code;
        private String name;
        private String provider;
        private boolean enabledUpload;
    }
}
