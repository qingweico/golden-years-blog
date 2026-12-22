package cn.qingweico.article;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author zqw
 * @date 2021/9/11
 */
@SpringBootApplication
@EnableScheduling
@MapperScan(basePackages = {"cn.qingweico.article.mapper"})
@ComponentScan(basePackages = {"cn.qingweico"})
@EnableFeignClients(basePackages = {"cn.qingweico.article", "cn.qingweico.core.clients"})
public class ArticleApplication {
   public static void main(String[] args) {
      SpringApplication.run(ArticleApplication.class, args);
   }
}
