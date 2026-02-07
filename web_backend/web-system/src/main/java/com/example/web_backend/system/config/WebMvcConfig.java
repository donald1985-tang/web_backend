package com.example.web_backend.system.config;

import com.example.web_backend.system.interceptor.TokenAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final TokenAuthInterceptor tokenAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册token认证拦截器
        registry.addInterceptor(tokenAuthInterceptor)
                .addPathPatterns("/api/**") // 拦截所有/api开头的请求
                .excludePathPatterns( // 排除不需要认证的接口
                        "/api/auth/login",
                        "/api/auth/logout",
                        "/api/system/log/page", // 日志查询接口允许访问
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/doc.html"
                );
    }
}