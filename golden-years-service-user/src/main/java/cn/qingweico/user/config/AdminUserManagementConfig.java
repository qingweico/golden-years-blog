package cn.qingweico.user.config;

import cn.qingweico.core.clients.AdminPermissionsClient;
import cn.qingweico.core.interceptor.AdminPermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AdminUserManagementConfig implements WebMvcConfigurer {
    private final AdminPermissionsClient permissions;

    public AdminUserManagementConfig(@Lazy AdminPermissionsClient permissions) {
        this.permissions = permissions;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminPermissionInterceptor(permissions, "blog:user:list"))
                .addPathPatterns("/user/query", "/user/changeUserStatus", "/user/resetPassword/*");
    }
}
