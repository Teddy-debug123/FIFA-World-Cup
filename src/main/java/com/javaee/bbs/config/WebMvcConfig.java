package com.javaee.bbs.config;

import com.javaee.bbs.controller.interceptor.ExInterceptor;
import com.javaee.bbs.controller.interceptor.LoginTicketInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author: tianzihe
 * @date: 2026/3/27 - 08:19
 * @mail: maxtian123@hotmail.com
 * @info:
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Autowired
    private ExInterceptor exInterceptor;
    @Autowired
    private LoginTicketInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(exInterceptor).
                addPathPatterns("/**/*.css","/**.js","/**/*.png","/**/*.jpg").excludePathPatterns("/index","/login","/register","/static/**","/code");
        registry.addInterceptor(loginInterceptor)
                .excludePathPatterns("/**/*.css","/**.js","/**/*.png","/**/*.jpg","/**/*.jpeg");

    }
}