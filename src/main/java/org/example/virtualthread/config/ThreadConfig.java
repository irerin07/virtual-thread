package org.example.virtualthread.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ThreadConfig {

    @Bean(name = "virtualThreadExecutor")
    public ExecutorService virtualThreadExecutor() {
        // JDK 21+에서 제공하는 가상 스레드 생성 팩토리
        return Executors.newVirtualThreadPerTaskExecutor();
    }

}