package cn.qingweico.core.interceptor;

import cn.qingweico.core.clients.AdminPermissionsClient;
import feign.FeignException;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class AdminPermissionInterceptor implements HandlerInterceptor {
    private final AdminPermissionsClient permissions;
    private final String permission;

    public AdminPermissionInterceptor(AdminPermissionsClient permissions, String permission) {
        this.permissions = permissions;
        this.permission = permission;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        try {
            if (permissions.allowed(token, permission)) {
                return true;
            }
        } catch (FeignException failure) {
            int status = failure.status();
            if (status == HttpServletResponse.SC_UNAUTHORIZED || status == HttpServletResponse.SC_FORBIDDEN) {
                response.setStatus(status);
            } else {
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            }
            return false;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return false;
    }
}
