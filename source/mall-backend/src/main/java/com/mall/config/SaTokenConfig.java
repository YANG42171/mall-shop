package com.mall.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Sa-Token 拦截器：默认拦截全部，登录/注册/商品浏览等公开接口在 excludePathPatterns 放行。
 * 管理员角色由 Controller 上的 @SaCheckRole("admin") 校验。
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            HttpServletRequest request = ((org.springframework.web.context.request.ServletRequestAttributes)
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes()).getRequest();
            // 放行 CORS 预检请求
            if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return;
            StpUtil.checkLogin();
        }))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/goods/list",
                        "/goods/category",
                        "/goods/*",
                        "/error"
                );
    }
}
