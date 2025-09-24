package org.example.service.impl;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.Future;

@Service
public class AsyncServiceImpl {

    @Async("taskExecutor")
    public Future<String> asyncTask() {
        try {
            Thread.sleep(5000);
            System.out.println("Execute method asynchronously - "
                    + Thread.currentThread().getName());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return new AsyncResult<>("async result");
    }
}
