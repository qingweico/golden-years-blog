package cn.qingweico.files.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Getter
@Setter
public class FileUploadRule {
    public static final String ARTICLE = "article-image";
    public static final String COMMENT = "comment-image";
    public static final String FEEDBACK = "feedback-image";

    @NotBlank(message = "请填写规则编码")
    @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9_-]{0,31}", message = "规则编码格式错误")
    private String code;
    @NotBlank(message = "请填写规则名称")
    @Size(max = 64, message = "规则名称最多 64 个字符")
    private String name;
    @NotBlank(message = "请选择默认存储")
    private String storageCode;
    private boolean enabled;
    private boolean checkSize;
    @Min(value = 0, message = "最小值不能为负数")
    @Max(value = 4294967295L, message = "最小值超出范围")
    private Long minSizeKb;
    @Min(value = 1, message = "最大值必须大于 0")
    @Max(value = 4294967295L, message = "最大值超出范围")
    private Long maxSizeKb;
    @Size(max = 255, message = "自定义提示最多 255 个字符")
    private String minSizeMessage;
    @Size(max = 255, message = "自定义提示最多 255 个字符")
    private String maxSizeMessage;
    private boolean checkSuffix;
    @Size(max = 512, message = "后缀列表最多 512 个字符")
    private String suffixes;
    @Size(max = 255, message = "自定义提示最多 255 个字符")
    private String suffixMessage;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime updateTime;

    public static boolean isImageRule(String code) {
        return "avatar".equalsIgnoreCase(code) || "website-image".equalsIgnoreCase(code)
                || ARTICLE.equalsIgnoreCase(code) || COMMENT.equalsIgnoreCase(code) || FEEDBACK.equalsIgnoreCase(code);
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public boolean isBuiltIn() {
        return "file".equalsIgnoreCase(code) || isImageRule(code);
    }

    public List<String> allowedSuffixes() {
        if (!StringUtils.hasText(suffixes)) {
            return Collections.emptyList();
        }
        return Arrays.stream(suffixes.split("[;,；，]"))
                .map(String::trim)
                .map(value -> value.toLowerCase(Locale.ROOT).replaceFirst("^\\.", ""))
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }
}
