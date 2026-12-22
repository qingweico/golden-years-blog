package cn.qingweico.files.clients;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Component
public class FileAdminAccess {
    private final FileAdminClient client;

    public FileAdminAccess(FileAdminClient client) {
        this.client = client;
    }

    public String require(String token, String permission) {
        if (!StringUtils.hasText(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        try {
            String id = client.actor(token, permission);
            if (!StringUtils.hasText(id)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
            return "admin:" + id;
        } catch (FeignException failure) {
            HttpStatus status = HttpStatus.resolve(failure.status());
            if (status != HttpStatus.UNAUTHORIZED && status != HttpStatus.FORBIDDEN) {
                status = HttpStatus.SERVICE_UNAVAILABLE;
            }
            throw new ResponseStatusException(status);
        }
    }
}
