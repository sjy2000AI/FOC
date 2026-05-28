package cn.wilmar.acrc.config.threadpool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @Description: 动态线程池配置类
 * @Author: xinpu
 * @Date: 2024-07-26 10:18
 * @Version: v1.0
 **/
@Configuration
@EnableAsync
@RefreshScope
@Slf4j
public class ThreadPoolConfig {
    @Value("${thread.pool.coreSize}")
    private Integer coreSize;
    @Value("${thread.pool.maxSize}")
    private Integer maxSize;
    @Value("${thread.pool.keepalive}")
    private Integer keepalive;
    @Value("${thread.pool.blockQueueSize}")
    private Integer blockQueueSize;

    @Bean("acrcTaskExecutor")
    public ThreadPoolTaskExecutor acrcThreadPoolExecutor() {
        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();
        // 设置核心线程数
        threadPoolTaskExecutor.setCorePoolSize(coreSize);
        // 配置最大线程数
        threadPoolTaskExecutor.setMaxPoolSize(maxSize);
        // 配置队列容量
        threadPoolTaskExecutor.setQueueCapacity(blockQueueSize);
        //设置空闲线程死亡时间，线程保持的存活时间
        threadPoolTaskExecutor.setKeepAliveSeconds(keepalive);
        // 给线程池设置名称
        threadPoolTaskExecutor.setThreadNamePrefix("acrcTaskExecutor-");
        // 设置拒绝策略.当工作队列已满,线程数为最大线程数的时候,接收新任务抛出RejectedExecutionException异常
        // 使用自定义的RejectedExecutionHandler来处理任务被拒绝的情况
        threadPoolTaskExecutor.setRejectedExecutionHandler(new CustomRejectedExecutionHandler());
        // 初始化线程池
        threadPoolTaskExecutor.initialize();

        // 确保在应用停止时线程池能被正确关闭
        Runtime.getRuntime().addShutdownHook(new Thread(threadPoolTaskExecutor::shutdown));
        return threadPoolTaskExecutor;
    }

    // 自定义的拒绝执行处理器，以更好地处理任务被拒绝的情况
    static class CustomRejectedExecutionHandler implements RejectedExecutionHandler {
        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            // 这里可以加入更详细的日志记录或发送警报等逻辑
            log.error("Task {} rejected from executor {}", r.toString(), executor.toString());
        }
    }
}