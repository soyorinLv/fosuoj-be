//package com.zrx.codesandbox.pool;
//
//import com.github.dockerjava.api.DockerClient;
//import com.github.dockerjava.api.command.CreateContainerCmd;
//import com.github.dockerjava.api.command.CreateContainerResponse;
//import com.github.dockerjava.api.model.Bind;
//import com.github.dockerjava.api.model.HostConfig;
//import com.github.dockerjava.api.model.Volume;
//import com.github.dockerjava.core.DefaultDockerClientConfig;
//import com.github.dockerjava.core.DockerClientBuilder;
//import com.github.dockerjava.core.DockerClientConfig;
//import lombok.extern.slf4j.Slf4j;
//
//import java.util.concurrent.CopyOnWriteArrayList;
//import java.util.concurrent.atomic.AtomicInteger;
//
//
//
///**
// * @version 1.0
// * @author: lkl
// */
//@Slf4j
//public class DockerContainerPool implements IDockerContainerPool{
//    //空闲连接池  使用线程安全的集合
//    private CopyOnWriteArrayList<String> freePool = new CopyOnWriteArrayList<>();
//
//    //活跃连接池  使用线程安全的集合
//    private CopyOnWriteArrayList<ContainerBean> activePool = new CopyOnWriteArrayList<>();
//
//    //连接池配置
//    private DockerPoolConfig dockerPoolConfigConfig;
//
//    //记录已创建的连接数
//    private AtomicInteger countConatiner = new AtomicInteger(0);
//
//    // 构造器中初始化
//    public DockerContainerPool(DockerPoolConfig config){
//        this.dockerPoolConfigConfig=config;
//        init();
//    }
//    protected DockerClient dockerClient;
//    // 初始化方法
//    public  void init(){
//        try {
//            // 我们的docker是不是每次都要加载呢？肯定不是的，只要加载一次就够了
//            DockerClientConfig custom = DefaultDockerClientConfig.createDefaultConfigBuilder()
//                    .withDockerHost("unix:///var/run/docker.sock")
//                    .build();
//            dockerClient = DockerClientBuilder.getInstance(custom).build();
//
//            for ( int i = 0; i < Integer.valueOf(dockerPoolConfigConfig.getInitSize());i++ ){
//                String container = createContainer();
//                freePool.add(container);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        //开启任务检查
//        //check();
//    }
//
//    /**
//     * 想法是这样的，所有容器都装配四种镜像
//     * @return
//     */
//    @Override
//    public String createContainer(String imageName,String userCodeParentPath,String volumnName) {
//        CreateContainerCmd containerCmd = dockerClient.createContainerCmd(imageName);
//        HostConfig hostConfig = new HostConfig();
//        hostConfig.setBinds(new Bind(userCodeParentPath, new Volume(volumnName)));
//        hostConfig.withCpuCount(1L);
//        hostConfig.withMemorySwap(0L);
//        hostConfig.withMemory(100 * 1000 * 1000L);
//        CreateContainerResponse createContainerResponse = containerCmd.withHostConfig(hostConfig)
//                .withNetworkDisabled(true)
//                .withReadonlyRootfs(true)
//                .withAttachStderr(true)
//                .withAttachStdin(true)
//                .withAttachStdout(true)
//                .withTty(true)
//                .exec();
//        String responseId = createContainerResponse.getId();
//        //++
//        countConatiner.incrementAndGet();
//        return responseId;
//    }
//    public synchronized ContainerBean getContainer(){
//        String container = null ;
//        if (! freePool.isEmpty()){
//            container = freePool.get(0 );
//            freePool.remove( 0 );
//        } else {
//            if (countConatiner.get() < Integer.valueOf(dockerPoolConfigConfig.getMaxSize())){
//                container = createContainer();
//            } else {
//                try {
//                    log.error( Thread.currentThread().getName() + ",连接池最大连接数为:"+dockerPoolConfigConfig.getMaxSize()+"已经满了，需要等待..." );
//                    wait( 1000 );
//                    return getContainer();
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//        }
//        ContainerBean poolEntry = new ContainerBean(container, System.currentTimeMillis());
//        // 获取连接干嘛的？不就是使用的吗？所以，每获取一个，就放入正在使用池中
//        activePool.add(poolEntry);
//        System.out.println(Thread.currentThread().getName() + ",获取并使用连接:"+container+",空闲线程数："+freePool.size()+","+
//                "再使用线程数:"+activePool.size()+",总的线程数:"+countConatiner.get());
//        return poolEntry;
//    }
//
//    @Override
//    public void release(String containerId) {
//
//    }
//}
