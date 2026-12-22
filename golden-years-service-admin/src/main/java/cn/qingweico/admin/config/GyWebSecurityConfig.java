package cn.qingweico.admin.config;

import cn.qingweico.security.filter.JwtAuthenticationTokenFilter;
import cn.qingweico.security.handle.ApiAccessDeniedHandler;
import cn.qingweico.security.handle.ApiAuthenticationEntryPoint;
import cn.qingweico.security.handle.LogoutSuccessHandlerImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.web.filter.CorsFilter;

import javax.annotation.Resource;

/**
 * spring security配置
 *
 * @author zqw
 * @date 2023/9/24
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Slf4j
public class GyWebSecurityConfig extends WebSecurityConfigurerAdapter {
    /**
     * 自定义用户认证逻辑
     */
    @Resource
    private UserDetailsService userDetailsService;

    /**
     * 认证失败处理类
     */
    @Resource
    private ApiAuthenticationEntryPoint unauthorizedHandler;

    /**
     *  授权失败处理器
     */
    private @Resource
    ApiAccessDeniedHandler apiAccessDeniedHandler;

    /**
     * 退出处理类
     */
    @Resource
    private LogoutSuccessHandlerImpl logoutSuccessHandler;

    /**
     * token认证过滤器
     */
    @Resource
    private JwtAuthenticationTokenFilter authenticationTokenFilter;

    /**
     * 跨域过滤器
     */
    @Resource
    private CorsFilter corsFilter;

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    /**
     * anyRequest          |   匹配所有请求路径
     * access              |   SpringEl表达式结果为true时可以访问
     * anonymous           |   匿名可以访问
     * denyAll             |   用户不能访问
     * fullyAuthenticated  |   用户完全认证可以访问（非remember-me下自动登录）
     * hasAnyAuthority     |   如果有参数, 参数表示权限, 则其中任何一个权限可以访问
     * hasAnyRole          |   如果有参数, 参数表示角色, 则其中任何一个角色可以访问
     * hasAuthority        |   如果有参数, 参数表示权限, 则其权限可以访问
     * hasIpAddress        |   如果有参数, 参数表示IP地址, 如果用户IP和参数匹配, 则可以访问
     * hasRole             |   如果有参数, 参数表示角色, 则其角色可以访问
     * permitAll           |   用户可以任意访问
     * rememberMe          |   允许通过remember-me登录的用户访问
     * authenticated       |   用户登录后可访问
     */
    @Override
    protected void configure(HttpSecurity httpSecurity) throws Exception {
        // 注解标记允许匿名访问的url
        ExpressionUrlAuthorizationConfigurer<HttpSecurity>.ExpressionInterceptUrlRegistry registry = httpSecurity.authorizeRequests();

        httpSecurity
                // CSRF禁用, 因为不使用session
                .csrf().disable()
                // 禁用HTTP响应标头
                .headers().cacheControl().disable()
                .and()
                // 配置异常处理器
                    .exceptionHandling()
                    // 认证失败处理类
                    .authenticationEntryPoint(unauthorizedHandler)
                    // 授权失败处理器
                    .accessDeniedHandler(apiAccessDeniedHandler)
                .and()
                    // 基于token, 不通过 Session 获取 SecurityContext,  所以不需要session
                    .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                    // 过滤请求
                    .authorizeRequests()
                    // 对于登录login  验证码captchaImage 允许匿名访问
                    .antMatchers("/login", "/captchaImage").permitAll()
                    .antMatchers(HttpMethod.GET, "/webConfig/getWebConfig", "/systemConfig/getSystemConfig", "/fl/portal/list").permitAll()
                    // 静态资源, 可匿名访问
                    .antMatchers(HttpMethod.GET, "/", "/*.html", "/**/*.html", "/**/*.css", "/**/*.js", "/profile/avatar/**").permitAll()
                    .antMatchers("/swagger-ui.html", "/swagger-resources/**", "/webjars/**", "/*/api-docs").permitAll()
                    // 除上面外的所有请求全部需要鉴权认证
                    .antMatchers("/druid/**").access("isAuthenticated() and @ss.hasPermi('monitor:druid:list')")
                    .antMatchers(HttpMethod.POST, "/category/**")
                        .access("isAuthenticated() and @ss.hasPermi('blog:category:list')")
                    .antMatchers(HttpMethod.POST, "/webConfig/**")
                        .access("isAuthenticated() and @ss.hasPermi('blog:website:list')")
                    .antMatchers(HttpMethod.POST, "/systemConfig/**")
                        .access("isAuthenticated() and @ss.hasPermi('blog:config:list')")
                    .anyRequest().authenticated()
                .and()
                    .headers().frameOptions().sameOrigin();
        // 添加Logout filter
        httpSecurity.logout().logoutUrl("/logout").addLogoutHandler(logoutSuccessHandler).logoutSuccessHandler(logoutSuccessHandler);
        // 添加JWT filter(将 JwtAuthenticationTokenFilter 放在 UsernamePasswordAuthenticationFilter 过滤器之前)
        httpSecurity.addFilterBefore(authenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);
        // 添加CORS filter
        httpSecurity.addFilterBefore(corsFilter, JwtAuthenticationTokenFilter.class);
        httpSecurity.addFilterBefore(corsFilter, LogoutFilter.class);
    }

    /**
     * 强散列哈希加密实现
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 身份认证接口
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }
}
