package com.zrx.codesandbox.pool;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.core.command.ExecStartResultCallback;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.*;

public class ContainerProxy implements AutoCloseable {
    private final String id;
    private final DockerClient dockerClient;
    private final DockerHikariPool pool;
    private final AtomicLong lastAccessTime = new AtomicLong();
    private final AtomicBoolean inUse = new AtomicBoolean(false);

    public ContainerProxy(String id, DockerClient dockerClient, DockerHikariPool pool) {
        this.id = id;
        this.dockerClient = dockerClient;
        this.pool = pool;
    }

    public boolean resetState() {
        try {
            ExecCreateCmdResponse exec = dockerClient.execCreateCmd(id)
                    .withCmd("sh", "-c", "rm -rf /tmp/* && echo '' > /app/logs.log")
                    .exec();
            dockerClient.execStartCmd(exec.getId())
                    .exec(new ExecStartResultCallback())
                    .awaitCompletion(10, TimeUnit.SECONDS);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void markInUse() {
        inUse.set(true);
        lastAccessTime.set(System.currentTimeMillis());
    }

    public long getInUseTime() {
        return System.currentTimeMillis() - lastAccessTime.get();
    }

    public String getId() {
        return id;
    }

    @Override
    public void close() {
        inUse.set(false);
        pool.release(this);
    }
}
