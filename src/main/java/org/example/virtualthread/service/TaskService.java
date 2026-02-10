package org.example.virtualthread.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TaskService {

    public String executeHeavyTask() {
        try {
            // 현재 실행 중인 스레드 정보 출력
            String threadName = Thread.currentThread().toString();
            log.info("작업 시작 - 실행 스레드: {}", threadName);

            // 1초간 대기 (블로킹 작업 시뮬레이션)
            Thread.sleep(1000);

            log.info("작업 완료 - 실행 스레드: {}", threadName);
            return "완료 (" + threadName + ")";
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}