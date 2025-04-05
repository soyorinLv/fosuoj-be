package com.zrx.codesandbox.pool;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.core.command.ExecStartResultCallback;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.concurrent.TimeUnit;

/**
 * @version 1.0
 * @author: lkl
 */
@Data
@AllArgsConstructor
public class ContainerBean {
    private String containerId;
    private Long startTime;



    private final DockerClient dockerClient;


    public ContainerBean(String id, DockerClient dockerClient) {
        this.containerId = id;
        this.dockerClient = dockerClient;
    }

    //执行清理
    public boolean resetState() {
        try {
            ExecCreateCmdResponse exec = dockerClient.execCreateCmd(containerId)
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

}
