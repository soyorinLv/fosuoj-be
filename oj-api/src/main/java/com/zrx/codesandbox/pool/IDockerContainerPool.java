package com.zrx.codesandbox.pool;

/**
 * @version 1.0
 * @author: lkl
 */
public interface IDockerContainerPool {
    // 获取容器(重复利用机制)
    public String  createContainer(String imageName,String userCodeParentPath,String volumnName);

    // 释放连接(可回收机制)
    public  void release(String containerId);
}
