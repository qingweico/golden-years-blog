package cn.qingweico.files.controller;

import cn.qingweico.core.base.BaseController;
import cn.qingweico.entity.User;
import cn.qingweico.files.clients.FileAdminAccess;
import cn.qingweico.files.model.FileRecord;
import cn.qingweico.files.model.FileUploadRule;
import cn.qingweico.files.repository.FileManageRepository;
import cn.qingweico.files.service.FileService;
import cn.qingweico.global.RedisConst;
import cn.qingweico.result.Response;
import cn.qingweico.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/fs")
@Slf4j
public class FileUploadController extends BaseController {
    private static final String MANAGE = "system:file:list";
    private final FileService uploads;
    private final FileManageRepository repository;
    private final FileAdminAccess admin;

    public FileUploadController(FileService uploads, FileManageRepository repository, FileAdminAccess admin) {
        this.uploads = uploads;
        this.repository = repository;
        this.admin = admin;
    }

    @PostMapping("/uploadFace")
    public Result uploadFace(@RequestParam("file") MultipartFile file,
                             @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token) throws IOException {
        boolean adminUpload = token != null && token.regionMatches(true, 0, "Bearer ", 0, 7);
        String actor = adminUpload ? admin.require(token, "blog:website:list") : requirePortalUser();
        String purpose = adminUpload ? "website-image" : "avatar";
        return Result.ok(Response.UPLOAD_SUCCESS, uploads.uploadImage(file, purpose, actor));
    }

    @PostMapping("/uploadSomeFiles")
    public Result uploadSomeFiles(@RequestParam("files") MultipartFile[] files) throws IOException {
        return uploadImages(files, FileUploadRule.ARTICLE, 10);
    }

    @PostMapping("/comment/images")
    public Result uploadCommentImage(@RequestParam("files") MultipartFile[] files) throws IOException {
        return uploadImages(files, FileUploadRule.COMMENT, 1);
    }

    private Result uploadImages(MultipartFile[] files, String purpose, int maxCount) throws IOException {
        String actor = requirePortalUser();
        if (files.length == 0 || files.length > maxCount) {
            log.warn("文件上传被拒绝, 规则编码: {}, 本次选择: {} 张, 最多允许: {} 张", purpose, files.length, maxCount);
            throw new IllegalArgumentException(maxCount == 1 ? "每条评论支持一张图片" : "每次请选择 1 到 " + maxCount + " 张图片");
        }
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(uploads.uploadImage(file, purpose, actor));
        }
        return Result.ok(Response.UPLOAD_SUCCESS, urls);
    }

    @PostMapping("/feedback/images")
    public Result uploadFeedbackImages(@RequestParam("files") MultipartFile[] files) throws IOException {
        String actor = requirePortalUser();
        if (files.length < 1 || files.length > 5) {
            return Result.error("每次请选择 1 到 5 张截图");
        }
        List<String> ids = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                if (file.getSize() > 4L * 1024 * 1024) {
                    throw new IllegalArgumentException("每张截图不能超过 4 MB");
                }
                ids.add(uploads.uploadFeedbackImage(file, actor));
            }
            return Result.ok(ids);
        } catch (IOException | RuntimeException failure) {
            for (String id : ids) {
                try {
                    uploads.remove(id);
                } catch (IOException | RuntimeException cleanup) {
                    log.warn("未能清理本次上传的反馈截图 {}", id, cleanup);
                }
            }
            throw failure;
        }
    }

    @GetMapping("/feedback/images/{id}")
    public ResponseEntity<InputStreamResource> feedbackImage(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
            @PathVariable String id) throws IOException {
        String owner = null;
        if (token != null && token.regionMatches(true, 0, "Bearer ", 0, 7)) {
            admin.require(token, "blog:feedback:list");
        } else {
            owner = requirePortalUser();
        }
        FileRecord file = find(id, false);
        if (!FileUploadRule.FEEDBACK.equals(file.getPurpose()) || file.isPublicAccess()
                || (owner != null && !owner.equals(file.getCreatedBy())) || !repository.isFeedbackImageLinked(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.getContentType()))
                .contentLength(file.getSizeBytes()).cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .body(new InputStreamResource(uploads.open(file)));
    }

    @GetMapping({"/admin/files", "/admin/files/{filter:unused-article-images|unused-comment-images|unused-feedback-images}"})
    public Result list(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                       @PathVariable(required = false) String filter,
                       @RequestParam(defaultValue = "") String name,
                       @RequestParam(defaultValue = "") String storage,
                       @RequestParam(defaultValue = "") String purpose,
                       @RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize) {
        admin.require(token, MANAGE);
        checkPagingParams(pageNum, pageSize);
        return Result.ok(repository.list(name.trim(), storage.trim(), purpose.trim(), pageNum, Math.min(pageSize, 100), filter));
    }

    @GetMapping("/admin/files/storage")
    public Result storageOptions(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token) {
        admin.require(token, MANAGE);
        return Result.ok(uploads.storageOptions());
    }

    @PostMapping("/admin/files")
    public Result upload(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                         @RequestParam("file") MultipartFile file,
                         @RequestParam(required = false) String storage) throws IOException {
        return Result.ok(uploads.uploadFile(file, storage, admin.require(token, MANAGE)));
    }

    @DeleteMapping("/admin/files/{id}")
    public Result remove(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                         @PathVariable String id) {
        String actor = admin.require(token, "system:file:remove");
        try {
            uploads.remove(id);
            return Result.ok(Response.DELETE_SUCCESS);
        } catch (IOException failure) {
            log.warn("文件删除失败, file ID: {}, 操作人 {}", id, actor, failure);
            return Result.error("删除文件失败, 已保留附件记录, 请检查存储后重试");
        }
    }

    @GetMapping("/admin/files/{id}/download")
    public ResponseEntity<InputStreamResource> download(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
            @PathVariable String id) throws IOException {
        admin.require(token, MANAGE);
        FileRecord file = find(id, false);
        if (FileUploadRule.FEEDBACK.equals(file.getPurpose())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "请在反馈详情中查看截图");
        }
        ContentDisposition disposition = ContentDisposition.builder("attachment")
                .filename(file.getOriginalName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.getSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noStore())
                .body(new InputStreamResource(uploads.open(file)));
    }

    @GetMapping("/media/{id}")
    public ResponseEntity<InputStreamResource> media(@PathVariable String id) throws IOException {
        FileRecord file = find(id, true);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .contentLength(file.getSizeBytes())
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                .body(new InputStreamResource(uploads.open(file)));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result invalid(IllegalArgumentException error) {
        return Result.error(error.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result> requestTooLarge() {
        log.warn("文件上传被拒绝, 原因: 请求大小超过服务接收上限");
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Result.error("上传请求超过服务接收上限"));
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<Result> storageFailed(IOException error, HttpServletRequest request) {
        if (!"POST".equals(request.getMethod())) {
            log.warn("读取文件失败", error);
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Result.error("文件存储暂不可用, 请稍后重试"));
    }

    private FileRecord find(String id, boolean publicOnly) {
        FileRecord result = repository.findReady(id, publicOnly);
        if (result == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "附件不存在");
        }
        return result;
    }

    private String requirePortalUser() {
        User user = getLoginUser(User.class, RedisConst.REDIS_USER_TOKEN, RedisConst.REDIS_USER_INFO);
        if (user == null || !StringUtils.hasText(user.getId())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return "user:" + user.getId();
    }
}
