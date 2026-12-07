package cn.qingweico.core.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "service-admin", contextId = "adminContentPermissions")
public interface AdminPermissionsClient {
    @GetMapping("/admin/permission")
    boolean allowed(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                    @RequestParam("permission") String permission);
}
