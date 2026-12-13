package cn.qingweico.files.storage;

import cn.qingweico.files.model.FileStorageType;
import cn.qingweico.files.service.IFileStorageService;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Component
public class LocalFileStorage implements IFileStorageService {
    @Override
    public String name() {
        return "local";
    }

    @Override
    public String put(FileStorageType config, String key, InputStream input, long size, String contentType) throws IOException {
        Path target = resolve(root(config), key);
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), ".upload-", ".tmp");
        try {
            long copied = Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
            if (copied != size) {
                throw new IOException("Incomplete upload");
            }
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target);
            }
            return target.toString();
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    @Override
    public InputStream open(FileStorageType config, String key) throws IOException {
        return Files.newInputStream(resolve(root(config), key));
    }

    @Override
    public void delete(FileStorageType config, String key) throws IOException {
        Path directory = root(config);
        Path target = resolve(directory, key);
        if (Files.notExists(target, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) || !target.toRealPath().startsWith(directory.toRealPath())) {
            throw new IOException("Invalid local file for deletion");
        }
        Files.deleteIfExists(target);
    }

    private static Path root(FileStorageType config) throws IOException {
        try {
            return config.localRoot();
        } catch (IllegalArgumentException error) {
            throw new IOException("Invalid local storage directory", error);
        }
    }

    private static Path resolve(Path root, String key) throws IOException {
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root) || path.equals(root)) {
            throw new IOException("Invalid file key");
        }
        return path;
    }
}
