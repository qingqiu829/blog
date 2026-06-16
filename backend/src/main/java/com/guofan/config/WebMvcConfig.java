package com.guofan.config;

import com.guofan.intercepter.LikeInterceptor;
import com.guofan.intercepter.LoginInterceptor;
import com.guofan.module.like.mapper.LikeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Autowired
    private LikeInterceptor likeInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 软鉴权：解决非游客点赞放行问题
        registry.addInterceptor(likeInterceptor)
                .addPathPatterns("/api/**")
                .order(1);

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns(
                        "/api/articles/publish",
                        "/api/articles/*/update",
                        "/api/articles/*/delete",
                        "/api/articles/*/comments/publish",
                        "/api/articles/comments/*",
                        "/api/articles/*/like",
                        "/api/user/logout",
                        "/api/notifications",
                        "/api/notifications/read-all"
                )
                .order(2);
    }
}