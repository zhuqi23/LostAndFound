package com.lostfound.config;

import com.lostfound.interceptor.JwtTokenUserInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

/**
 * 配置类，注册web层相关组件
 */
@Configuration
@Slf4j
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    /**
     * 注册自定义拦截器
     *
     * @param registry
     */
    protected void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")
                .addPathPatterns("/post/**") // 拦截帖子相关接口
                .addPathPatterns("/comment/**")
                .addPathPatterns("/subscription/**")
                .addPathPatterns("/notification/**")
                .excludePathPatterns("/user/wxlogin",
                        "/favicon.ico",
                        "/doc.html", // 放行 Swagger UI 页面
                        "/webjars/**", // 放行 Swagger 静态资源
                        "/v3/api-docs/**", // Springdoc 接口文档（3.x）
                        "/swagger-resources/**", // Springfox 资源（2.x）
                        "/post/upload",
                        "/images/**", // <--- 必须添加这一行！！放行图片访问
                        "/post/list", // 放行列表查询
                        "/comment/list/**", // 放行评论列表查询
                        "/user/debug/login" // 放行测试登录接口
                         );
    }

    /**
     * 设置静态资源映射
     * @param registry
     */
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        // 映射上传图片路径
        registry.addResourceHandler("/images/**").addResourceLocations("file:D:/upload/");
    }
}
