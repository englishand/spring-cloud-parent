package org.example.rabbitmq.consumer;

import lombok.extern.slf4j.Slf4j;
import org.example.rabbitmq.config.RabbitCallbackConfig;
import org.example.rabbitmq.config.TopicConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RabbitCallbackConsumer {

    @RabbitListener(queues = RabbitCallbackConfig.queue_name)
    public void receive(String message) {
        log.info("{}:Received message: {}", RabbitCallbackConfig.queue_name,message);
    }
}
