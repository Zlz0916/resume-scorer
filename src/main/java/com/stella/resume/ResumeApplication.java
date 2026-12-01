package com.stella.resume;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 简历智能评分服务启动类。
 *
 * <p>{@code @EnableAsync} 是核心：上传接口必须立刻返回，
 * 真正耗时的 LLM 评分放到线程池里跑。
 */
@SpringBootApplication
@ConfigurationPropertiesScan("com.stella.resume")
@EnableAsync
public class ResumeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeApplication.class, args);
    }
}
