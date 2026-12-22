package cn.qingweico.files.service;

import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.files.model.FileUploadRule;
import cn.qingweico.files.repository.FileStorageConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class FileStorageConfigService {
    private final FileStorageConfigRepository configs;

    public FileStorageConfigService(FileStorageConfigRepository configs) {
        this.configs = configs;
    }

    @Transactional
    public void saveRule(FileUploadRule rule, boolean create) {
        rule.setName(rule.getName().trim());
        if (rule.isCheckSize()) {
            Long min = rule.getMinSizeKb();
            Long max = rule.getMaxSizeKb();
            Assert.isTrue(min != null || max != null, "请至少设置一个大小限制");
            Assert.isTrue(min == null || max == null || min <= max, "最小值不能大于最大值");
        }
        List<String> suffixes = rule.allowedSuffixes();
        if (rule.isCheckSuffix()) {
            Assert.notEmpty(suffixes, "请填写允许的后缀");
            for (String suffix : suffixes) {
                Assert.isTrue(suffix.matches("[a-z0-9]{1,20}"), "文件后缀只能包含字母和数字, 长度为 1 到 20 位");
            }
            if (FileUploadRule.isImageRule(rule.getCode())) {
                Assert.isTrue(Arrays.asList("jpg", "jpeg", "png").containsAll(suffixes), "图片入口仅支持 JPG、JPEG 和 PNG");
            }
        }
        rule.setSuffixes(String.join(";", suffixes));
        FileStorageType storage = configs.lockStorage(rule.getStorageCode());
        Assert.notNull(storage, "选择的存储配置不存在");
        rule.setStorageCode(storage.getCode());
        checkDefaultStorage(rule, storage);
        if (create) {
            configs.addRule(rule);
        } else {
            int updated = configs.updateRule(rule);
            Assert.isTrue(updated > 0 || configs.findRule(rule.getCode()) != null, "上传规则不存在");
        }
    }

    @Transactional
    public void removeRule(String code) {
        FileUploadRule rule = configs.findRule(code);
        Assert.notNull(rule, "上传规则不存在");
        Assert.isTrue(!rule.isBuiltIn(), "内置上传规则可停用, 不能删除");
        configs.removeRule(rule.getCode());
    }

    private static void checkDefaultStorage(FileUploadRule rule, FileStorageType storage) {
        if (!rule.isEnabled()) {
            return;
        }
        Assert.isTrue(storage.isEnabledUpload(), "规则「" + rule.getName() + "」需要启用的默认存储");
        if (FileUploadRule.isImageRule(rule.getCode()) && !FileUploadRule.FEEDBACK.equalsIgnoreCase(rule.getCode())) {
            Assert.hasText(storage.getPublicBaseUrl(), "规则「" + rule.getName() + "」需要配置图片访问地址");
        }
    }

    @Transactional
    public void saveStorage(FileStorageType type, boolean create) {
        FileStorageType previous = create ? null : requireStorage(type.getCode());
        if (previous != null) {
            Assert.isTrue(previous.getProvider().equals(type.getProvider()), "已创建的存储方式不能修改");
        }
        type.setName(type.getName().trim());
        String prefix = type.getObjectPrefix() == null ? "" : type.getObjectPrefix().trim();
        Assert.isTrue(FileStorageType.validPrefix(prefix), "对象前缀支持字母、数字、下划线和连字符, 目录间用 / 分隔");
        type.setObjectPrefix(prefix);
        type.setPublicBaseUrl(trimToNull(type.getPublicBaseUrl()));
        if (type.getPublicBaseUrl() != null) {
            checkUrl(type.getPublicBaseUrl(), "图片访问地址", true);
        }
        switch (type.getProvider()) {
            case "local":
                validateLocal(type);
                break;
            case "aliyun-oss":
                validateOss(type, previous);
                break;
            default:
                throw new IllegalArgumentException("暂不支持该存储方式");
        }
        if (create) {
            configs.addStorage(type);
            return;
        }
        if (!previous.sameLocation(type) && configs.locationInUse(type.getCode())) {
            Assert.isTrue(!StringUtils.hasText(previous.getLocalDirectory())
                    && !StringUtils.hasText(previous.getEndpoint()) && !StringUtils.hasText(previous.getBucket()),
                    "存储已有文件, 请为新位置新增存储配置");
        }
        for (FileUploadRule rule : configs.rulesForStorage(type.getCode())) {
            checkDefaultStorage(rule, type);
        }
        configs.updateStorage(type);
    }

    private static void validateLocal(FileStorageType type) {
        type.setEndpoint(null);
        type.setBucket(null);
        type.setAccessKeyId(null);
        type.setAccessKeySecret(null);
        type.setLocalDirectory(trimToNull(type.getLocalDirectory()));
        if (type.isEnabledUpload() || type.getLocalDirectory() != null) {
            type.localRoot();
        }
    }

    private static void validateOss(FileStorageType type, FileStorageType previous) {
        type.setLocalDirectory(null);
        type.setEndpoint(trimToNull(type.getEndpoint()));
        type.setBucket(trimToNull(type.getBucket()));
        if (type.getEndpoint() != null) {
            String endpoint = type.getEndpoint();
            checkUrl(endpoint.contains("://") ? endpoint : "https://" + endpoint, "Endpoint", false);
        }
        if (type.getBucket() != null) {
            Assert.isTrue(type.getBucket().matches("[a-z0-9][a-z0-9-]{1,61}[a-z0-9]"), "Bucket 名称格式错误");
        }

        type.setAccessKeyId(trimToNull(type.getAccessKeyId()));
        type.setAccessKeySecret(trimToNull(type.getAccessKeySecret()));
        if (previous != null && type.getAccessKeyId() == null && type.getAccessKeySecret() == null) {
            Assert.isTrue(!StringUtils.hasText(previous.getAccessKeySecret())
                    || Objects.equals(previous.getEndpoint(), type.getEndpoint()), "修改 Endpoint 时请重新填写访问凭据");
            type.setAccessKeyId(previous.getAccessKeyId());
            type.setAccessKeySecret(previous.getAccessKeySecret());
        }
        Assert.isTrue(StringUtils.hasText(type.getAccessKeyId()) == StringUtils.hasText(type.getAccessKeySecret()),
                "请同时填写 AccessKey ID 和 AccessKey Secret");
        if (type.isEnabledUpload()) {
            Assert.hasText(type.getEndpoint(), "请填写 Endpoint");
            Assert.hasText(type.getBucket(), "请填写 Bucket");
            Assert.hasText(type.getAccessKeyId(), "请填写 OSS 访问凭据");
        }
    }

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static void checkUrl(String value, String field, boolean allowPath) {
        try {
            URI url = new URI(value);
            boolean valid = ("https".equalsIgnoreCase(url.getScheme()) || "http".equalsIgnoreCase(url.getScheme()))
                    && url.getHost() != null && url.getUserInfo() == null && url.getPort() <= 65535
                    && url.getQuery() == null && url.getFragment() == null
                    && (allowPath || url.getPath().isEmpty() || "/".equals(url.getPath()));
            Assert.isTrue(valid, field + "格式错误");
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException(field + "格式错误");
        }
    }

    @Transactional
    public void removeStorage(String code) {
        FileStorageType storage = requireStorage(code);
        Assert.isTrue(configs.rulesForStorage(storage.getCode()).isEmpty(), "存储正被上传规则引用, 请先更换默认存储");
        Assert.isTrue(!configs.hasFiles(storage.getCode()), "存储已有文件, 可停用上传, 不能删除");
        configs.removeStorage(storage.getCode());
    }

    private FileStorageType requireStorage(String code) {
        FileStorageType storage = configs.lockStorage(code);
        Assert.notNull(storage, "存储配置不存在");
        return storage;
    }
}
