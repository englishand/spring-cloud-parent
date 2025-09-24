package org.example.rabbitmq.consumer;

import org.example.rabbitmq.config.HelloWorldConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class HelloWorldConsumer {

    @RabbitListener(queues = HelloWorldConfig.HELLO_WORLD_QUEUE_NAME)
    public void receive(String msg){
        System.out.println("msg="+msg);
    }

    @RabbitListener(queues = HelloWorldConfig.HELLO_WORLD_QUEUE_NAME)
    public void receive2(String msg){
        System.out.println("msg="+msg);
    }
}
