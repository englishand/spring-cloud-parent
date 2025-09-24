package org.example.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.example.entity.ProductMessage;
import org.example.service.ProductService;
import org.example.service.impl.AsyncServiceImpl;
import org.example.utils.CloudConfigUtil;
import org.example.utils.NacosUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@RestController
@RequestMapping(value = "/product")
public class ProductController {

    Logger log = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;
    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;
    @Autowired
    private NacosUtil nacosUtil;
    @Autowired
    private CloudConfigUtil cloudConfigUtil;
    @Autowired
    private AsyncServiceImpl asyncService;

    @RequestMapping(value = "/getProductById",method = {RequestMethod.GET,RequestMethod.POST})
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "myCircuitBreakerName",fallbackMethod = "fallback")//配置熔断器
    @RateLimiter(name = "myRateLimiter",fallbackMethod = "myRateLimiterFallback")
    public ProductMessage getProductById(@RequestParam("id")String id){
//        try {
//            TimeUnit.SECONDS.sleep(3);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
            if (id.equals("f58e2f88421c48c1a6b830efd95c21fd")){
            throw new RuntimeException("测试异常");
        }
        log.info("nacosUtil:{}", nacosUtil.getName());
        log.info("CloudConfigUtil:{}",cloudConfigUtil.getName());
        log.info("线程池：{} getProductById_timeOut,id:{}", Thread.currentThread().getName(), id);
        this.checkCircuitBreaker();
//        try {
            log.info("当前处理时间1：{}",System.currentTimeMillis());
            asyncService.asyncTask();
            log.info("当前处理时间2：{}",System.currentTimeMillis());
//            log.info("返回结果:{}",future.get());
//        } catch (ExecutionException | InterruptedException e) {
//            throw new RuntimeException(e);
//        }
        return productService.getProductById(id);
    }

    //该方法为服务降级后的兜底处理方法
    public ProductMessage fallback(@RequestParam("id")String id,Throwable throwable){
        this.checkCircuitBreaker();
        ProductMessage productMessage = new ProductMessage();
        productMessage.setRoleName("服务降低兜底方法"+id);
        log.error("error message:{}",throwable.getMessage());
        return productMessage;
    }

    //限流
    public ProductMessage myRateLimiterFallback(@RequestParam("id")String id,Throwable throwable){
        log.error("error message:{}",throwable.getMessage());
        ProductMessage productMessage = new ProductMessage();
        productMessage.setRoleName("被限流了");
        return productMessage;
    }

    /**
     * 检查Resilience4j的断路器（CircuitBreaker）是否处于半开（HALF_OPEN）状态
     */
    public void checkCircuitBreaker(){
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("myCircuitBreakerName");

        CircuitBreaker.State state = circuitBreaker.getState();
        switch (state) {
            case CLOSED:
                System.out.println("CircuitBreaker is CLOSED");
                break;
            case OPEN:
                System.out.println("CircuitBreaker is OPEN");
                break;
            case HALF_OPEN:
                System.out.println("CircuitBreaker is HALF_OPEN");
                break;
            default:
                System.out.println("CircuitBreaker is in an unknown state");
                break;
        }
    }

}
