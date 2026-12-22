package cn.qingweico.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class AdminMonitoringConfig implements org.springframework.web.servlet.config.annotation.WebMvcConfigurer {
    @org.springframework.beans.factory.annotation.Value("${ruoyi.profile}")
    private String profile;

    @Override
    public void addResourceHandlers(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry registry) {
        String root = java.nio.file.Paths.get(profile, "avatar").toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/profile/avatar/**").addResourceLocations(root.endsWith("/") ? root : root + "/");
    }

    @Bean(destroyMethod = "shutdown", autowireCandidate = false)
    public ScheduledExecutorService scheduledExecutorService() {
        return Executors.newScheduledThreadPool(2);
    }
}
