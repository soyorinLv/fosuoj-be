package com.zrx.codesandbox.interceptor;

/**
 * @version 1.0
 * @author: lkl
 */

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RequestCounterInterceptor implements HandlerInterceptor {

    // 全局计数器，记录当前活跃请求数
    private static final AtomicInteger activeRequests = new AtomicInteger(0);

    // 提供静态方法以便其他组件获取当前活跃请求数
    public static int getActiveRequestCount() {
        return activeRequests.get();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        activeRequests.incrementAndGet();
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        activeRequests.decrementAndGet();
    }
}

