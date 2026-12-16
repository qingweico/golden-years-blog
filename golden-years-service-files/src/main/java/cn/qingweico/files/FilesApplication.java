package cn.qingweico.files;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author zqw
 * @date 2021/9/8
 */
@SpringBootApplication
@EnableFeignClients(basePackages = "cn.qingweico.files.clients")
@ComponentScan(basePackages = "cn.qingweico")
public class FilesApplication {
    public static void main(String[] args) {
        SpringApplication.run(FilesApplication.class, args);
    }
}
