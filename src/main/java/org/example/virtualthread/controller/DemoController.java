package org.example.virtualthread.controller;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import org.example.virtualthread.service.TaskService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

@RestController
public class DemoController {

    private final TaskService taskService;
    private final ExecutorService virtualThreadExecutor;

    // 생성자 주입
    public DemoController(TaskService taskService,
                          @Qualifier("virtualThreadExecutor") ExecutorService virtualThreadExecutor) {
        this.taskService = taskService;
        this.virtualThreadExecutor = virtualThreadExecutor;
    }

    // 1. 일반 요청: 톰캣의 플랫폼 스레드가 끝까지 처리함
    @GetMapping("/standard")
    public String standardRequest() {
        return taskService.executeHeavyTask();
    }

    // 2. 특정 요청: Virtual Thread로 처리 (비동기 처리)
    @GetMapping("/virtual")
    public CompletableFuture<String> virtualRequest() {
        // CompletableFuture를 사용하여 작업을 가상 스레드 Executor에 위임합니다.
        // 이렇게 하면 톰캣 스레드는 즉시 해방되고, 실제 작업은 가상 스레드가 처리합니다.
        return CompletableFuture.supplyAsync(taskService::executeHeavyTask, virtualThreadExecutor);
    }

    @GetMapping("/api/heavy-io")
    public DeferredResult<Map<String, Object>> heavyIo() {
        DeferredResult<Map<String, Object>> deferredResult = new DeferredResult<Map<String, Object>>(5000L);

        virtualThreadExecutor.execute(() -> {
            try {
                Thread.sleep(Duration.ofSeconds(2)); // I/O 시뮬레이션

                deferredResult.setResult(Map.of(
                        "isVirtual", Thread.currentThread().isVirtual(),
                        "thread", Thread.currentThread().getName(),
                        "data", "heavy result"
                ));
            } catch (Exception e) {
                deferredResult.setErrorResult(e);
            }
        });

        return deferredResult; // Tomcat 스레드 즉시 반환
    }
}