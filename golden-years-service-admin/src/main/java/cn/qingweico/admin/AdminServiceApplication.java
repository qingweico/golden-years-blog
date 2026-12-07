package cn.qingweico.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author zqw
 * @date 2021/9/10
 */
@SpringBootApplication
@MapperScan(basePackages = {"cn.qingweico.admin.mapper", "cn.qingweico.admin.ruoyi.system.mapper",
        "cn.qingweico.admin.ruoyi.quartz.mapper"}, nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@ComponentScan(basePackages = "cn.qingweico", nameGenerator = cn.qingweico.admin.config.AdminBeanNameGenerator.class)
@EnableFeignClients
@EnableAsync
@EnableAspectJAutoProxy(exposeProxy = true)
public class AdminServiceApplication {
   public static void main(String[] args) {
      SpringApplication.run(AdminServiceApplication.class, args);
   }
}
