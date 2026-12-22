package cn.qingweico.files.storage;

import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.files.service.IFileStorageService;
import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
public class OssFileStorage implements IFileStorageService {
    @Override
    public String name() {
        return "aliyun-oss";
    }

    @Override
    public String put(FileStorageType config, String key, InputStream input, long size, String contentType) throws IOException {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(size);
        metadata.setContentType(contentType);
        metadata.setObjectAcl(CannedAccessControlList.Private);

        OSS client = connect(config);
        try {
            client.putObject(config.getBucket(), key, input, metadata);
            return "oss://" + config.getBucket() + "/" + key;
        } catch (OSSException | ClientException error) {
            throw new IOException("Object storage upload failed", error);
        } finally {
            client.shutdown();
        }
    }

    @Override
    public InputStream open(FileStorageType config, String key) throws IOException {
        OSS client = connect(config);
        try {
            InputStream content = client.getObject(config.getBucket(), key).getObjectContent();
            return new FilterInputStream(content) {
                @Override
                public void close() throws IOException {
                    try {
                        super.close();
                    } finally {
                        client.shutdown();
                    }
                }
            };
        } catch (OSSException | ClientException error) {
            client.shutdown();
            throw new IOException("Object storage download failed", error);
        } catch (RuntimeException error) {
            client.shutdown();
            throw error;
        }
    }

    @Override
    public void delete(FileStorageType config, String key) throws IOException {
        OSS client = connect(config);
        try {
            client.deleteObject(config.getBucket(), key);
        } catch (OSSException error) {
            if (!"NoSuchKey".equals(error.getErrorCode())) {
                throw new IOException("Object storage deletion failed", error);
            }
        } catch (ClientException error) {
            throw new IOException("Object storage deletion failed", error);
        } finally {
            client.shutdown();
        }
    }

    private OSS connect(FileStorageType config) throws IOException {
        if (!StringUtils.hasText(config.getEndpoint()) || !StringUtils.hasText(config.getBucket())
                || !StringUtils.hasText(config.getAccessKeyId()) || !StringUtils.hasText(config.getAccessKeySecret())) {
            throw new IOException("Object storage configuration is incomplete");
        }
        try {
            return new OSSClientBuilder().build(config.getEndpoint(), config.getAccessKeyId(), config.getAccessKeySecret());
        } catch (ClientException | IllegalArgumentException error) {
            throw new IOException("Object storage client initialization failed", error);
        }
    }
}
