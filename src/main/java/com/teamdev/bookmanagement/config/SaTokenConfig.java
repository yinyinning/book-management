package com.teamdev.bookmanagement.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import com.teamdev.bookmanagement.common.BusinessException;
import com.teamdev.bookmanagement.entity.User;
import com.teamdev.bookmanagement.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class SaTokenConfig implements WebMvcConfigurer {

    private final UserService userService;

    @Override
    public void addInterceptors(InterceptorRegistry registry){
        // 只拦截 /api/**（接口）。前后端打成一个 jar 后，前端页面(/, /login, /home 等)
        // 和静态文件(/assets/** 等)都由本后端托管，若用 "/**" 会把页面也拦成 401 导致白屏。
        registry.addInterceptor(new SaInterceptor(handle-> checkLoginAndStatus()))
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/ping",
                        "/api/user/login",
                        "/api/user/email/login",
                        "/api/user/register",
                        "/api/captcha",
                        "/api/user/password/send/email-code",
                        "/api/user/password/reset",
                        "/api/user/binding/send/email-code"
                );
    }
    private void checkLoginAndStatus(){
        StpUtil.checkLogin();
        User user=userService.lambdaQuery().eq(User::getId,StpUtil.getLoginIdAsLong()).one();
        if (user==null||user.getStatus()==0){
            throw new BusinessException(403,"账号已禁用");
        }
    }
}
