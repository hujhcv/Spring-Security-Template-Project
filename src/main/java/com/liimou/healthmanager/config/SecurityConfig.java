package com.liimou.healthmanager.config;

import com.liimou.healthmanager.security.AccessDeniedHandlerImpl;
import com.liimou.healthmanager.security.JwtAuthenticationFilter;
import com.liimou.healthmanager.security.UnauthorizedHandlerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/*
1. 启用 Web 安全支持
 @EnableWebSecurity 会导入 WebSecurityConfiguration 配置类，该类负责创建 FilterChainProxy（即 Spring Security 的核心过滤器
 springSecurityFilterChain），并将其注册到 Servlet 容器中，从而拦截 HTTP 请求进行安全控制。
2. 启用 @Configuration 类作为安全配置源
 通常配合继承 WebSecurityConfigurerAdapter（在 Spring Security 5.7 之前）或直接实现 SecurityFilterChain Bean（Spring Security 5.7+ 推荐方式）来定制安全策略。
3. 自动配置整合
 在 Spring Boot 中，如果你引入了 spring-boot-starter-security，即使不加 @EnableWebSecurity，也会自动配置基本安全（默认登录页、CSRF 等）。
 但一旦你自定义了安全配置类并加上 @EnableWebSecurity，就会覆盖默认配置，由你完全控制安全策略。
*/
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 启用 方法级别的安全控制，允许你在 Service 或 Controller 的方法上 使用 @PreAuthorize, @PostAuthorize, @Secured, @RolesAllowed 等注解进行权限控制。
                      // 在方法调用前/后进行权限校验。 支持 SpEL 表达式（如 @PreAuthorize("hasRole('ADMIN')")）
public class SecurityConfig {

    @Autowired
    private UnauthorizedHandlerImpl unauthorizedHandler;

    @Autowired
    private AccessDeniedHandlerImpl accessDeniedHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
//        return authConfig.getAuthenticationManager();
//    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

//    @Bean
//    public JwtAuthenticationProvider jwtAuthenticationProvider() {
//        return new JwtAuthenticationProvider();
//    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 由于使用的是jwt，这里不需要csrf防护
        http.csrf(CsrfConfigurer::disable)
                //基于token，所以不需要session
                .sessionManagement(sess->sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth->auth
                        //允许对于网站静态资源的无授权访问
//                        .requestMatchers(HttpMethod.GET,"/","/*.html","/favicon.ico").permitAll()
                        .requestMatchers(
                                "/",                  // 根路径
                                "/*.html",            // HTML 页面
                                "/favicon.ico",       // 浏览器图标
                                "/robots.txt",        // 搜索引擎爬虫协议
                                "/manifest.json",     // PWA 清单文件
                                "/error",             // Spring Boot 默认错误页
                                "/static/**",         // 静态资源
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()
                        //对登录注册允许匿名访问
                        .requestMatchers(
                                "/user/login",
                                "/user/register",
                                "/user/welcome"
                        ).permitAll()
                        // Role-based endpoints
//                        .requestMatchers("/user/user/**").hasAuthority("ROLE_USER")
//                        .requestMatchers("/user/auth_admin").hasAuthority("ROLE_EDITOR")
//                        .requestMatchers("/user/auth_editor").hasAuthority("ROLE_EDITOR")
                        //跨域请求会先进行一次options请求
                        .requestMatchers(HttpMethod.OPTIONS).permitAll()
                        // 除上面外的所有请求全部需要鉴权认证
                        .anyRequest().authenticated()
                )
                //禁用缓存
                .headers(hc->hc
                        .cacheControl(HeadersConfigurer.CacheControlConfig::disable)
                )
                //使用自定义provider
//                .authenticationProvider(jwtAuthenticationProvider())
                //添加JWT filter
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                //添加自定义未授权和未登录结果返回
                .exceptionHandling(ec->ec
                        .accessDeniedHandler(accessDeniedHandler)
                        .authenticationEntryPoint(unauthorizedHandler));
        return http.build();
    }
}
