package cn.qingweico.article.config;

import cn.qingweico.core.clients.AdminPermissionsClient;
import cn.qingweico.core.interceptor.AdminPermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AdminContentConfig implements WebMvcConfigurer {
    private final AdminPermissionsClient permissions;

    public AdminContentConfig(@Lazy AdminPermissionsClient permissions) {
        this.permissions = permissions;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminPermissionInterceptor(permissions, "blog:article:list"))
                .addPathPatterns("/article/admin/**");
        registry.addInterceptor(new AdminPermissionInterceptor(permissions, "blog:comment:list"))
                .addPathPatterns("/comment/admin/**");
        registry.addInterceptor(new AdminPermissionInterceptor(permissions, "blog:tag:list"))
                .addPathPatterns("/tag/query", "/tag/saveOrUpdate", "/tag/delete", "/tag/delete/*");
    }
}
