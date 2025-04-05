package com.zrx.codesandbox.impl_pool.template;

import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Volume;
import com.zrx.codesandbox.model.ExecuteCodeRequest;
import com.zrx.codesandbox.model.ExecuteCodeResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public abstract class CodeSandboxTemplatePool extends CodeSandboxTemplate {

    // 初始、最小、最大池大小配置
    private static final int INITIAL_POOL_SIZE = 5;
    private static final int MIN_POOL_SIZE = 3;
    private static final int MAX_POOL_SIZE = 10;

    // 容器池，保存容器ID
    private static final BlockingQueue<String> containerPool = new LinkedBlockingQueue<>(MAX_POOL_SIZE);
    // 当前池中容器数量
    private static final AtomicInteger currentPoolSize = new AtomicInteger(0);
    // 确保池只初始化一次
    private static final AtomicBoolean isInitialized = new AtomicBoolean(false);

    public CodeSandboxTemplatePool() {
        super();
        initContainerPool();
    }

    /**
     * 初始化 Docker 容器池（只执行一次）
     */
    private static void initContainerPool() {
        if (isInitialized.compareAndSet(false, true)) {
            startDocker(); // 初始化 dockerClient 等（在 CodeSandboxTemplate 中实现）
            for (int i = 0; i < INITIAL_POOL_SIZE; i++) {
                String containerId = createContainer();
                containerPool.offer(containerId);
                currentPoolSize.incrementAndGet();
            }
            log.info("Docker 容器池初始化完成，共创建 {} 个容器", INITIAL_POOL_SIZE);
        }
    }

    /**
     * 从池中获取一个容器ID（支持超时等待）
     */
    protected static String getContainerFromPool() throws InterruptedException {
        // 等待最多 10 秒获取容器
        return containerPool.poll(10, java.util.concurrent.TimeUnit.SECONDS);
    }

    /**
     * 归还容器到池中
     */
    protected static void returnContainerToPool(String containerId) {
        if (containerId != null) {
            containerPool.offer(containerId);
        }
    }

    /**
     * 创建 Docker 容器（用于初始化及扩容）
     */
    protected static String createContainer() {
        try {
            CreateContainerCmd containerCmd = dockerClient.createContainerCmd(ImageName);
            HostConfig hostConfig = new HostConfig();
            // 绑定用户代码目录（每次执行时 userCodeParentPath 会动态生成）
            hostConfig.setBinds(new Bind(userCodeParentPath, new Volume(volumnName)));
            hostConfig.withCpuCount(1L);
            hostConfig.withMemorySwap(0L);
            hostConfig.withMemory(100 * 1000 * 1000L);
            CreateContainerResponse response = containerCmd.withHostConfig(hostConfig)
                    .withNetworkDisabled(true)
                    .withReadonlyRootfs(true)
                    .withAttachStderr(true)
                    .withAttachStdin(true)
                    .withAttachStdout(true)
                    .withTty(true)
                    .exec();
            String id = response.getId();
            log.info("创建新容器: {}", id);
            return id;
        } catch (Exception e) {
            log.error("创建容器失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 动态扩容：增加一个新容器（当当前池未达到 MAX_POOL_SIZE 时）
     */
    public static void expandPool() {
        if (currentPoolSize.get() < MAX_POOL_SIZE) {
            String containerId = createContainer();
            containerPool.offer(containerId);
            currentPoolSize.incrementAndGet();
            log.info("扩容：当前池大小为 {}", currentPoolSize.get());
        }
    }

    /**
     * 动态缩容：移除一个空闲容器（当当前池大于 MIN_POOL_SIZE 时）
     */
    public static void shrinkPool() {
        if (currentPoolSize.get() > MIN_POOL_SIZE) {
            String containerId = containerPool.poll();
            if (containerId != null) {
                try {
                    dockerClient.removeContainerCmd(containerId).exec();
                    currentPoolSize.decrementAndGet();
                    log.info("缩容：当前池大小为 {}", currentPoolSize.get());
                } catch (Exception e) {
                    log.error("缩容失败", e);
                }
            }
        }
    }

    /**
     * 重写 executeCode：从池中借用容器执行代码，执行完毕后归还容器
     */
    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
        String containerId = null;
        try {
            containerId = getContainerFromPool();
            if (containerId == null) {
                log.warn("没有可用容器，拒绝请求");
                return getErrorResponse(new RuntimeException("当前资源紧张，请稍后再试"));
            }
            this.containerId = containerId; // 绑定当前执行的容器
            log.info("使用容器 {} 执行代码", containerId);
            super.containerId=containerId;
            // 调用父类的执行流程（编译、运行等）
            return super.executeCode(executeCodeRequest);
        } catch (Exception e) {
            log.error("执行代码时发生异常", e);
            return getErrorResponse(e);
        } finally {
            if (containerId != null) {
                returnContainerToPool(containerId);
                log.info("容器 {} 归还到池中", containerId);
            }
        }
    }

    /**
     * 由于容器复用，不在执行完后删除或销毁容器
     */
    @Override
    public void stopContainer() {
        log.info("跳过容器停止，使用池化复用容器");
    }

    @Override
    public void removeContainer() {
        log.info("跳过容器销毁，使用池化复用容器");
    }
}


