package com.zrx.codesandbox.impl_pool;

/**
 * @version 1.0
 * @author: lkl
 */
import lombok.extern.slf4j.Slf4j;
import com.zrx.codesandbox.impl_pool.template.CodeSandboxTemplatePool;
import java.util.Timer;
import java.util.TimerTask;

@Slf4j
public class LoadBalancer {

    // 模拟请求队列长度（实际应根据系统真实请求数统计）
    private volatile int requestQueueSize = 0;

    // 每 5 秒监控一次
    public LoadBalancer() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                // 模拟获取当前请求队列长度（此处仅作示例，可替换为实际统计逻辑）
                int currentRequest = getRequestQueueSize();
                log.info("当前请求队列：{}", currentRequest);
                // 如果请求量大，且容器池未达到最大值，则扩容
                if (currentRequest > 5) {
                    log.info("检测到高负载，扩容容器池");
                    CodeSandboxTemplatePool.expandPool();
                }
                // 如果请求量较低，且容器池超过最小值，则缩容
                else if (currentRequest < 2) {
                    log.info("检测到低负载，缩容容器池");
                    CodeSandboxTemplatePool.shrinkPool();
                }
            }
        }, 5000, 5000);
    }

    // 模拟获取请求队列长度
    private int getRequestQueueSize() {
        // 实际情况中应统计当前待处理的判题请求数量
        return requestQueueSize;
    }

    // 模拟增加请求（外部可调用）
    public void addRequest() {
        requestQueueSize++;
    }

    // 模拟处理完一个请求
    public void removeRequest() {
        if (requestQueueSize > 0) {
            requestQueueSize--;
        }
    }
}

