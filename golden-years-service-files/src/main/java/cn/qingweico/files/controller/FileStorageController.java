package cn.qingweico.files.controller;

import cn.qingweico.files.clients.FileAdminAccess;
import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.files.model.FileUploadRule;
import cn.qingweico.files.repository.FileStorageConfigRepository;
import cn.qingweico.files.service.FileService;
import cn.qingweico.files.service.FileStorageConfigService;
import cn.qingweico.result.Result;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/fs/admin")
public class FileStorageController {
    private static final String RULE = "system:fileStorageRule:";
    private static final String TYPE = "system:fileStorageType:";
    private final FileAdminAccess admin;
    private final FileStorageConfigRepository configs;
    private final FileStorageConfigService service;
    private final FileService files;

    public FileStorageController(FileAdminAccess admin, FileStorageConfigRepository configs,
                                 FileStorageConfigService service, FileService files) {
        this.admin = admin;
        this.configs = configs;
        this.service = service;
        this.files = files;
    }

    @GetMapping("/storage-rules")
    public Result rules(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token) {
        admin.require(token, RULE + "list");
        Map<String, Object> data = new HashMap<>();
        data.put("rows", configs.listRules());
        data.put("storages", files.storageChoices());
        return Result.ok(data);
    }

    @PostMapping("/storage-rules")
    public Result addRule(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                          @Valid @RequestBody FileUploadRule rule) {
        admin.require(token, RULE + "add");
        service.saveRule(rule, true);
        return Result.ok();
    }

    @PutMapping("/storage-rules")
    public Result updateRule(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                             @Valid @RequestBody FileUploadRule rule) {
        admin.require(token, RULE + "edit");
        service.saveRule(rule, false);
        return Result.ok();
    }

    @DeleteMapping("/storage-rules/{code}")
    public Result removeRule(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                             @PathVariable String code) {
        admin.require(token, RULE + "remove");
        service.removeRule(code);
        return Result.ok();
    }

    @GetMapping("/storage-types")
    public Result types(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token) {
        admin.require(token, TYPE + "list");
        return Result.ok(configs.listStorageTypes());
    }

    @PostMapping("/storage-types")
    public Result addType(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                          @Valid @RequestBody FileStorageType type) {
        admin.require(token, TYPE + "add");
        service.saveStorage(type, true);
        return Result.ok();
    }

    @PutMapping("/storage-types")
    public Result updateType(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                             @Valid @RequestBody FileStorageType type) {
        admin.require(token, TYPE + "edit");
        service.saveStorage(type, false);
        return Result.ok();
    }

    @DeleteMapping("/storage-types/{code}")
    public Result removeType(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token,
                             @PathVariable String code) {
        admin.require(token, TYPE + "remove");
        service.removeStorage(code);
        return Result.ok();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result invalid(IllegalArgumentException error) {
        return Result.error(error.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result invalidForm(MethodArgumentNotValidException error) {
        return Result.error(error.getBindingResult().getAllErrors().get(0).getDefaultMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result invalidData() {
        return Result.error("请检查填写的数据格式");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result duplicate() {
        return Result.error("编码已存在, 请更换编码");
    }
}
