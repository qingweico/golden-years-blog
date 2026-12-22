package cn.qingweico.files.service;

import cn.qingweico.files.model.FileStorageType;

import java.io.IOException;
import java.io.InputStream;

public interface IFileStorageService {
    String name();

    /** 返回文件最终保存位置, 供日志使用, 不包含访问凭据或签名参数  */
    String put(FileStorageType config, String key, InputStream input, long size, String contentType) throws IOException;

    InputStream open(FileStorageType config, String key) throws IOException;

    // A retry must succeed when the object has already been removed.
    void delete(FileStorageType config, String key) throws IOException;
}
