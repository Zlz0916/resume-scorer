package com.stella.resume.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步线程池配置。
 *
 * <p>为什么不直接用默认的 {@code SimpleAsyncTaskExecutor}？
 * 它每次请求都新建线程，没有上限——简历分析这种慢任务一旦堆积，会把机器拖死。
 * 这里用固定大小的池 + 有界队列，把资源关在笼子里。
 *
 * <p>为什么拒绝策略用 {@link ThreadPoolExecutor.CallerRunsPolicy}？
 * 队列满了说明系统压力大，让提交任务的线程自己跑一次，相当于「反压」，
 * 既不会丢任务，也不会无限制堆内存。
 */
@Configuration
public class AsyncConfig {

    @Bean("resumeAnalysisExecutor")
    public ThreadPoolTaskExecutor resumeAnalysisExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("resume-analysis-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
