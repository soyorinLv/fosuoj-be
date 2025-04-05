package com.zrx.codesandbox.pool;

/**
 * @version 1.0
 * @author: lkl
 */
import com.github.dockerjava.api.*;
import com.github.dockerjava.api.command.*;
import com.github.dockerjava.api.model.*;
import com.github.dockerjava.core.*;

import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.IntStream;

public class DockerHikariPool {
    private static volatile DockerHikariPool instance;
    private final BlockingQueue<ContainerProxy> idleQueue = new LinkedBlockingQueue<>();
    private final Set<ContainerProxy> activeSet = ConcurrentHashMap.newKeySet();
    private final DockerClient dockerClient;
    private final ScheduledExecutorService housekeeper;
    private final AtomicInteger totalContainers = new AtomicInteger(0);

    // 配置参数
    private static final int MAX_POOL_SIZE = 50;
    private static final int MIN_IDLE = 5;
    private static final long VALIDATION_INTERVAL_MS = 30_000;
    private static final long LEAK_DETECTION_THRESHOLD_MS = 300_000;

    // 私有构造函数（单例）
    private DockerHikariPool(String imageName, String volumePath) {
        this.dockerClient = DockerClientBuilder.getInstance(
                DefaultDockerClientConfig.createDefaultConfigBuilder()
                        .withDockerHost("unix:///var/run/docker.sock")
                        .build()
        ).build();

        // 预热容器
        warmupContainers(MIN_IDLE);

        // 启动维护线程
        this.housekeeper = Executors.newSingleThreadScheduledExecutor();
        this.housekeeper.scheduleAtFixedRate(
                this::performMaintenance,
                VALIDATION_INTERVAL_MS,
                VALIDATION_INTERVAL_MS,
                TimeUnit.MILLISECONDS
        );
    }

    // 双检锁单例
    public static DockerHikariPool getInstance() {
        if (instance == null) {
            synchronized (DockerHikariPool.class) {
                if (instance == null) {
                    instance = new DockerHikariPool("judge-image", "/data");
                }
            }
        }
        return instance;
    }

    public ContainerProxy getContainer() throws TimeoutException {
        // 快速路径：尝试直接获取空闲容器
        ContainerProxy container = idleQueue.poll();
        if (container != null && validateContainer(container)) {
            activeSet.add(container);
            container.markInUse();
            return container;
        }

        // 创建新容器（如果未达上限）
        if (totalContainers.get() < MAX_POOL_SIZE) {
            ContainerProxy newContainer = createContainer();
            activeSet.add(newContainer);
            totalContainers.incrementAndGet();
            return newContainer;
        }

        // 阻塞等待（支持超时）
        try {
            container = idleQueue.poll(5, TimeUnit.SECONDS);
            if (container != null && validateContainer(container)) {
                activeSet.add(container);
                return container;
            }
            throw new TimeoutException("No container available");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted");
        }
    }

    public void release(ContainerProxy container) {
        if (container.resetState()) {
            activeSet.remove(container);
            idleQueue.offer(container);
        } else {
            destroyContainer(container);
        }
    }

    private ContainerProxy createContainer() {
        CreateContainerResponse response = dockerClient.createContainerCmd("judge-image")
                .withHostConfig(new HostConfig()
                        .withBinds(new Bind("/host/code", new Volume("/container/code")))
                        .withNetworkMode("none")
                        .withCpuCount(1L)
                        .withMemory(100 * 1024 * 1024L)
                ).exec();
        dockerClient.startContainerCmd(response.getId()).exec();
        return new ContainerProxy(response.getId(), dockerClient, this);
    }

    private void warmupContainers(int count) {
        IntStream.range(0, count).forEach(i -> {
            ContainerProxy container = createContainer();
            idleQueue.offer(container);
            totalContainers.incrementAndGet();
        });
    }

    private void performMaintenance() {
        // 健康检查
        idleQueue.removeIf(container -> !validateContainer(container));

        // 泄漏检测
        activeSet.removeIf(container -> {
            if (container.getInUseTime() > LEAK_DETECTION_THRESHOLD_MS) {
                destroyContainer(container);
                return true;
            }
            return false;
        });

        // 弹性扩容
        if (idleQueue.size() < MIN_IDLE && totalContainers.get() < MAX_POOL_SIZE) {
            int needed = MIN_IDLE - idleQueue.size();
            IntStream.range(0, needed).forEach(i -> idleQueue.offer(createContainer()));
        }
    }

    private boolean validateContainer(ContainerProxy container) {
        try {
            return dockerClient.inspectContainerCmd(container.getId())
                    .exec()
                    .getState()
                    .getRunning();
        } catch (Exception e) {
            return false;
        }
    }

    private void destroyContainer(ContainerProxy container) {
        try {
            dockerClient.stopContainerCmd(container.getId()).withTimeout(2).exec();
            dockerClient.removeContainerCmd(container.getId()).exec();
            totalContainers.decrementAndGet();
        } catch (Exception e) {
            // 记录日志
        }
    }

    public void shutdown() {
        housekeeper.shutdown();
        idleQueue.forEach(this::destroyContainer);
        activeSet.forEach(this::destroyContainer);
    }
}
