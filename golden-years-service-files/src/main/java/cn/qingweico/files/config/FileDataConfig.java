package cn.qingweico.files.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.servlet.MultipartConfigElement;

@Configuration
@EnableTransactionManagement
public class FileDataConfig {
    // Limit temporary disk usage per request. Per-file upload policies live in the database.
    private static final long MAX_REQUEST_BYTES = 128L * 1024 * 1024;

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        return new MultipartConfigElement("", -1, MAX_REQUEST_BYTES, 0);
    }

    @Bean(destroyMethod = "close")
    @ConfigurationProperties(prefix = "spring.datasource")
    public DruidDataSource fileDataSource(@Value("${spring.datasource.masterUrl}") String url) {
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setUrl(url);
        return dataSource;
    }

    @Bean
    public DataSourceTransactionManager fileTransactionManager(DruidDataSource fileDataSource) {
        return new DataSourceTransactionManager(fileDataSource);
    }

    @Bean
    public JdbcTemplate fileJdbc(DruidDataSource fileDataSource) {
        return new JdbcTemplate(fileDataSource);
    }
}
