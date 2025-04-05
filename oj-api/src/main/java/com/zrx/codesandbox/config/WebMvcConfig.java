package com.zrx.codesandbox.config;

/**
 * @version 1.0
 * @author: lkl
 */

import com.zrx.codesandbox.interceptor.RequestCounterInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    //@Autowired
    private RequestCounterInterceptor requestCounterInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestCounterInterceptor)
                .addPathPatterns("/runCode/**"); // 拦截所有请求
        //添加一个密钥拦截器
    }
}

