package cn.qingweico.files.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
public class FileStorageType {
    @NotBlank(message = "请填写存储编码")
    @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9_-]{0,31}", message = "存储编码格式错误")
    private String code;
    @NotBlank(message = "请填写存储名称")
    @Size(max = 64, message = "存储名称最多 64 个字符")
    private String name;
    @NotBlank(message = "请选择存储方式")
    private String provider;
    @Size(max = 512, message = "本地目录最多 512 个字符")
    private String localDirectory;
    @Size(max = 512, message = "Endpoint 最多 512 个字符")
    private String endpoint;
    @Size(max = 128, message = "Bucket 最多 128 个字符")
    private String bucket;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 255, message = "AccessKey ID 最多 255 个字符")
    private String accessKeyId;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 255, message = "AccessKey Secret 最多 255 个字符")
    private String accessKeySecret;
    @Size(max = 512, message = "图片访问地址最多 512 个字符")
    private String publicBaseUrl;
    @Size(max = 160, message = "对象前缀最多 160 个字符")
    private String objectPrefix;
    private boolean groupByDate;
    private boolean enabledUpload;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean credentialsConfigured;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean inUse;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean locationInUse;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime updateTime;

    public Path localRoot() {
        if (!StringUtils.hasText(localDirectory)) {
            throw new IllegalArgumentException("请填写本地目录");
        }
        try {
            Path root = Paths.get(localDirectory);
            if (!root.isAbsolute()) {
                throw new IllegalArgumentException("本地目录必须使用文件服务器上的绝对路径");
            }
            return root.normalize();
        } catch (InvalidPathException failure) {
            throw new IllegalArgumentException("本地目录格式错误");
        }
    }

    public boolean sameLocation(FileStorageType other) {
        return Objects.equals(provider, other.provider)
                && Objects.equals(localDirectory, other.localDirectory)
                && Objects.equals(endpoint, other.endpoint)
                && Objects.equals(bucket, other.bucket);
    }

    public static boolean validPrefix(String prefix) {
        return prefix.isEmpty() || prefix.matches("[a-zA-Z0-9_-]+(?:/[a-zA-Z0-9_-]+)*");
    }
}
