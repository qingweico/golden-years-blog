package cn.qingweico.files.service;

import cn.qingweico.convert.ByteUnitConverter;
import cn.qingweico.files.model.FileRecord;
import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.files.model.FileUploadOptions;
import cn.qingweico.files.model.FileUploadOptions.StorageOption;
import cn.qingweico.files.model.FileUploadRule;
import cn.qingweico.files.repository.FileManageRepository;
import cn.qingweico.files.repository.FileStorageConfigRepository;
import cn.qingweico.io.FileUtils;
import cn.qingweico.util.text.Convert;
import cn.qingweico.util.upload.FileLogUtils;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FileService {
    private static final String MANAGED_FILE = "file";
    private static final DateTimeFormatter DATE_PATH = DateTimeFormatter.ofPattern("yyyy/MM");

    private final FileManageRepository repository;
    private final FileStorageConfigRepository configRepository;
    private final Map<String, IFileStorageService> providers;

    public FileService(FileManageRepository repository, FileStorageConfigRepository configRepository,
                       List<IFileStorageService> providers) {
        this.repository = repository;
        this.configRepository = configRepository;
        this.providers = providers.stream().collect(Collectors.toMap(IFileStorageService::name, provider -> provider));
    }

    public List<StorageOption> storageChoices() {
        List<StorageOption> options = configRepository.listStorages();
        options.forEach(option -> option.setEnabledUpload(option.isEnabledUpload()
                && providers.containsKey(option.getProvider())));
        return options;
    }

    public FileUploadOptions storageOptions() {
        FileUploadRule rule = configRepository.findRule(MANAGED_FILE);
        List<StorageOption> options = storageChoices();
        if (rule == null || !rule.isEnabled()) {
            return new FileUploadOptions(options, null, false, null, null, Collections.emptyList());
        }
        return new FileUploadOptions(options, rule.getStorageCode(), true,
                rule.isCheckSize() ? rule.getMinSizeKb() : null,
                rule.isCheckSize() ? rule.getMaxSizeKb() : null,
                rule.isCheckSuffix() ? rule.allowedSuffixes() : Collections.emptyList());
    }

    public FileRecord uploadFile(MultipartFile file, String storage, String actor) throws IOException {
        FileRecord record = new FileRecord();
        record.setPurpose(MANAGED_FILE);
        save(file, record, actor, storage);
        return record;
    }

    public String uploadImage(MultipartFile file, String purpose, String actor) throws IOException {
        FileRecord image = new FileRecord();
        image.setPurpose(purpose);
        image.setPublicAccess(true);
        FileStorageType config = save(file, image, actor, null);
        return config.getPublicBaseUrl().trim().replaceFirst("/+$", "") + "/fs/media/" + image.getId();
    }

    public InputStream open(FileRecord file) throws IOException {
        FileStorageType config = storageFor(file);
        return providers.get(config.getProvider()).open(config, file.getObjectKey());
    }

    @Transactional(rollbackFor = IOException.class)
    public void remove(String id) throws IOException {
        FileRecord file = repository.lockForRemoval(id);
        if (file == null) {
            return;
        }
        if (!"ready".equals(file.getStatus()) && !"failed".equals(file.getStatus())) {
            throw new IllegalArgumentException("文件正在处理中，请稍后重试");
        }
        if (file.isPublicAccess()) {
            String usage = repository.findImageUsage(file.getId());
            if (usage != null) {
                throw new IllegalArgumentException("该图片正用于" + usage + "，请先替换或移除引用");
            }
        }

        FileStorageType config = storageFor(file);
        // Keep the row locked and roll back the metadata change if the storage provider fails.
        repository.remove(file.getId());
        providers.get(config.getProvider()).delete(config, file.getObjectKey());
    }

    private FileStorageType storageFor(FileRecord file) {
        FileStorageType config = configRepository.findStorage(file.getStorage());
        if (config == null || !providers.containsKey(config.getProvider())) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "文件存储暂不可用");
        }
        return config;
    }

    private FileUploadRule uploadRule(String purpose) {
        FileUploadRule rule = configRepository.findRule(purpose);
        if (rule == null || !rule.isEnabled()) {
            throw new IllegalArgumentException("该入口已暂停上传");
        }
        return rule;
    }

    private FileStorageType uploadStorage(String code) {
        FileStorageType config = configRepository.findStorage(code);
        if (config == null || !config.isEnabledUpload() || !providers.containsKey(config.getProvider())) {
            throw new IllegalArgumentException("所选存储未启用");
        }
        if ("local".equals(config.getProvider())) {
            // Validate legacy configuration before reserving a file record.
            config.localRoot();
        }
        return config;
    }

    private FileStorageType save(MultipartFile file, FileRecord record, String actor, String storage) throws IOException {
        long started = System.nanoTime();
        String id = IdWorker.getIdStr();
        String name = safeFileName(file == null ? null : file.getOriginalFilename());
        long size = file == null ? 0 : file.getSize();
        record.setId(id);
        record.setCreatedBy(actor);
        record.setOriginalName(name);
        record.setSizeBytes(size);
        log.info("文件上传开始, file ID: {}, {}\"{}\", 大小 {}", id, purposeName(record.getPurpose()),
                logValue(name), ByteUnitConverter.convert(size));

        String stage = "读取上传配置";
        try {
            FileUploadRule rule = uploadRule(record.getPurpose());
            storage = StringUtils.hasText(storage) ? storage.trim() : rule.getStorageCode();
            FileStorageType config = uploadStorage(storage);
            record.setStorage(config.getCode());
            if (record.isPublicAccess() && !StringUtils.hasText(config.getPublicBaseUrl())) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "未配置图片访问地址");
            }

            stage = "校验文件";
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("请选择非空文件");
            }
            checkSize(rule, size);
            if (name.length() > 255) {
                throw new IllegalArgumentException("文件名不能超过 255 个字符");
            }
            String location;
            try (BufferedInputStream input = new BufferedInputStream(file.getInputStream())) {
                validateContent(input, file.getContentType(), rule, record);
                record.setObjectKey(objectKey(config, id, record.getExtension()));

                stage = "登记附件";
                repository.insert(record, config);
                stage = "写入存储「" + logValue(config.getName()) + "」";
                location = writeFile(record, config, input);
                stage = "更新附件状态";
                repository.finish(id, "ready");
                record.setStatus("ready");
            }
            log.info("文件上传成功, file ID: {}, 耗时 {} 毫秒, 保存路径 {}", id, elapsedMs(started), FileLogUtils.singleLine(location));
            return config;
        } catch (IllegalArgumentException rejected) {
            log.warn("文件上传被拒绝, file ID: {}, 原因 {}", id, logValue(rejected.getMessage()));
            throw rejected;
        } catch (IOException | RuntimeException failure) {
            log.error("文件上传失败, file ID: {}, 失败环节 {}, 原因 {}", id, stage, failureReason(failure));
            throw failure;
        }
    }

    private static void validateContent(BufferedInputStream input, String declaredType, FileUploadRule rule,
                                        FileRecord record) throws IOException {
        String type = record.isPublicAccess() ? imageType(input) : contentType(declaredType);
        String suffix = extension(record.getOriginalName());
        if (record.isPublicAccess()) {
            suffix = imageExtension(type, suffix);
        }
        if (rule.isCheckSuffix() && !rule.allowedSuffixes().contains(suffix)) {
            throw new IllegalArgumentException(messageOrDefault(rule.getSuffixMessage(), "不支持该文件后缀"));
        }
        record.setExtension(suffix);
        record.setContentType(type);
    }

    private String writeFile(FileRecord record, FileStorageType config, InputStream input) throws IOException {
        try {
            return providers.get(config.getProvider()).put(config, record.getObjectKey(), input,
                    record.getSizeBytes(), record.getContentType());
        } catch (IOException | RuntimeException failure) {
            try {
                repository.finish(record.getId(), "failed");
            } catch (RuntimeException updateFailure) {
                failure.addSuppressed(updateFailure);
                log.error("无法将文件标记为上传失败, file ID: {}, 原因 {}", record.getId(), failureReason(updateFailure));
            }
            throw failure;
        }
    }

    private static String purposeName(String purpose) {
        return switch (purpose) {
            case "avatar" -> "用户头像";
            case "article-image" -> "文章图片";
            case "website-image" -> "网站图片";
            case MANAGED_FILE -> "后台附件";
            default -> "文件";
        };
    }

    private static String failureReason(Throwable error) {
        if (error instanceof ResponseStatusException) {
            return logValue(((ResponseStatusException) error).getReason());
        }
        if (error instanceof DataAccessException) return "数据库操作失败";
        Throwable cause = NestedExceptionUtils.getMostSpecificCause(error);
        if (cause instanceof AccessDeniedException) return "没有文件或目录的访问权限";
        if (cause instanceof NoSuchFileException) return "文件或目录不存在";
        if (cause instanceof SocketTimeoutException) return "连接存储服务超时";
        if (error instanceof IOException) return "文件读写失败";
        return "文件服务内部异常";
    }

    private static long elapsedMs(long started) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
    }

    private static String logValue(String value) {
        if (value == null) return "-";
        String limited = value.length() > 255 ? value.substring(0, 255) + "…" : value;
        return FileLogUtils.singleLine(limited);
    }

    private static void checkSize(FileUploadRule rule, long size) {
        if (!rule.isCheckSize()) {
            return;
        }
        Long min = rule.getMinSizeKb();
        Long max = rule.getMaxSizeKb();
        if (min != null && size < min * 1024) {
            throw new IllegalArgumentException(messageOrDefault(rule.getMinSizeMessage(), "文件大小不能小于 " + min + " KB"));
        }
        if (max != null && size > max * 1024) {
            throw new IllegalArgumentException(messageOrDefault(rule.getMaxSizeMessage(), "文件大小不能大于 " + max + " KB"));
        }
    }

    private static String messageOrDefault(String message, String fallback) {
        return StringUtils.hasText(message) ? message : fallback;
    }

    private static String objectKey(FileStorageType config, String id, String suffix) throws IOException {
        String prefix = StringUtils.hasText(config.getObjectPrefix()) ? config.getObjectPrefix().trim() : "";
        if (!FileStorageType.validPrefix(prefix)) {
            throw new IOException("Invalid file storage object prefix");
        }
        String datePath = config.isGroupByDate() ? DATE_PATH.format(LocalDate.now()) + "/" : "";
        String key = (prefix.isEmpty() ? "" : prefix + "/") + datePath + id + (suffix.isEmpty() ? "" : "." + suffix);
        if (key.length() > 255) {
            throw new IOException("File key exceeds 255 characters");
        }
        return key;
    }

    private static String safeFileName(String name) {
        if (name == null) return "file";
        String normalized = name.replace('\\', '/');
        String base = normalized.substring(normalized.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cntrl}]", "").trim();
        if (base.isEmpty() || ".".equals(base) || "..".equals(base)) return "file";
        return base;
    }

    private static String extension(String name) {
        int dot = name.lastIndexOf('.');
        if (dot <= 0) return "";
        String suffix = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return suffix.matches("[a-z0-9]{1,20}") ? suffix : "";
    }

    private static String imageExtension(String contentType, String suffix) {
        String detected = MediaType.IMAGE_PNG_VALUE.equals(contentType) ? "png" : "jpg";
        if (suffix.isEmpty() || detected.equals(suffix) || ("jpg".equals(detected) && "jpeg".equals(suffix))) {
            return suffix.isEmpty() ? detected : suffix;
        }
        throw new IllegalArgumentException("图片后缀与文件内容不一致");
    }

    private static String contentType(String value) {
        if (value != null && value.length() <= 127 && value.matches("[a-zA-Z0-9!#$&^_.+-]+/[a-zA-Z0-9!#$&^_.+-]+")) {
            return value;
        }
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    private static String imageType(BufferedInputStream input) throws IOException {
        input.mark(8);
        byte[] header = new byte[8];
        try {
            new DataInputStream(input).readFully(header);
        } catch (EOFException error) {
            throw new IllegalArgumentException("仅支持 JPG 或 PNG 图片");
        }
        input.reset();
        if (header[0] == (byte) 0xff && header[1] == (byte) 0xd8 && header[2] == (byte) 0xff) {
            return MediaType.IMAGE_JPEG_VALUE;
        }
        byte[] png = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
        if (Arrays.equals(header, png)) {
            return MediaType.IMAGE_PNG_VALUE;
        }
        throw new IllegalArgumentException("仅支持 JPG 或 PNG 图片");
    }
}
