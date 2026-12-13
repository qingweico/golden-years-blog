package cn.qingweico.files.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "service-admin", contextId = "fileAdminIdentity")
public interface FileAdminClient {
    @GetMapping("/admin/permission/actor")
    String actor(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                 @RequestParam("permission") String permission);
}
