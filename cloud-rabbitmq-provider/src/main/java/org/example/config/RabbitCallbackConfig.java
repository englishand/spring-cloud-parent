package org.example.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * 消息发送方确认机制测试
 * 定义配置类，实现 RabbitTemplate.ConfirmCallback 和 RabbitTemplate.ReturnsCallback 两个接口，
 * 这两个接口，前者的回调用来确定消息到达交换器，后者则会在消息路由到队列失败时被调用。
 * 定义 initRabbitTemplate 方法并添加 @PostConstruct 注解，在该方法中为 rabbitTemplate 分别配置这两个 Callback。
 */
@Slf4j
//@Configuration
public class RabbitCallbackConfig implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    public static final String exchange_name = "callback_exchange";
    public static final String queue_name = "callback_queue";

//    @Autowired
//    private RabbitTemplate rabbitTemplate;

    @Bean
    public Queue callbackQueue() {
        return new Queue(queue_name, true);
    }

    @Bean
    public TopicExchange callbackTopicExchange() {
        return new TopicExchange(exchange_name);
    }

    @Bean
    public Binding callbackBinding() {
        return BindingBuilder.bind(callbackQueue()).to(callbackTopicExchange()).with(queue_name);
    }

//    @PostConstruct
//    public void init() {
//        rabbitTemplate.setConfirmCallback(this);
//        rabbitTemplate.setReturnsCallback(this);
//    }

    @Override
    public void confirm(CorrelationData correlationData, boolean b, String s) {
        if (b){
            log.info("correlationData:{},成功到达交换器",correlationData.getId());
        }else {
            log.info("{}:消息发送失败",correlationData.getId());
        }
    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("{}:消息未成功路由到队列",returnedMessage.getMessage().getMessageProperties().getMessageId());
    }
}
