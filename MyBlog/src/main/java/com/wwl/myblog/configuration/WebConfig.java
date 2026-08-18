package com.wwl.myblog.configuration;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
public class WebConfig implements WebMvcConfigurer {
    /*
     * 【关于拦截器的疑问解答】
     * WebConfig 和 LoginInterceptor 是“配置”与“具体实现”的关系，两者缺一不可：
     * 1. WebConfig (当前类)：是拦截器的【注册与配置中心】。负责决定“拦截哪些URL路径”（如下面的文章写操作接口）。
     * 2. LoginInterceptor：是拦截器的【具体实现类】。负责编写“拦截到请求后具体执行的校验逻辑”（如验证Token、判断管理员权限等）。
     * 简单来说：WebConfig 决定“在哪里设卡”，LoginInterceptor 决定“设卡后怎么检查证件”。
     */
    // 添加拦截器（文章写操作：登录 + 管理员校验；AI 接口：登录即可用，防 API 额度被盗刷）
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns(
                        "/wwl/article/insert",
                        "/wwl/article/delete/**",
                        "/wwl/ai/**",
                        "/wwl/comment/addComment",
                        "/wwl/comment/deleteComment/**"

                );
    }

    //跨域请求（前后端分离）
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
