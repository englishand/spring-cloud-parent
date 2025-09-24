package org.example.rabbitmq.consumer;

import lombok.extern.slf4j.Slf4j;
import org.example.rabbitmq.config.TopicConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TopicConsumer {

    @RabbitListener(queues = TopicConfig.HUAWEI_NIEW_QUEUE_NAME)
    public void receive(String message) {
        log.info("{}:Received message: {}", TopicConfig.HUAWEI_NIEW_QUEUE_NAME,message);
    }

    @RabbitListener(queues = TopicConfig.IPHONE_NIEW_QUEUE_NAME)
    public void receive2(String message) {
        log.info("{}:Received message: {}", TopicConfig.IPHONE_NIEW_QUEUE_NAME,message);
    }

    @RabbitListener(queues = TopicConfig.XIAOMI_NIEW_QUEUE_NAME)
    public void receive3(String message) {
        log.info("{}:Received message: {}", TopicConfig.XIAOMI_NIEW_QUEUE_NAME,message);
    }
}
