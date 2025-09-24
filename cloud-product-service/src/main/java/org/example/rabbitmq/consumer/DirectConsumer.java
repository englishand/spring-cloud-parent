package org.example.rabbitmq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.rabbitmq.config.DirectConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class DirectConsumer {

    @RabbitListener(queues = DirectConfig.myQueueName02)
    public void handleMsg(String msg) {
        log.info("{}:Received message:{} ", DirectConfig.myQueueName02, msg);
    }

    //concurrency表示该消费者，将会同时存在5个子线程去消费线程
    @RabbitListener(queues = DirectConfig.myQueueName03,concurrency = "5")
    public void handleMsg2(Message msg, Channel channel) {
        log.info("{}:Received message:{} ", DirectConfig.myQueueName03, msg);

        long deliveryTag = msg.getMessageProperties().getDeliveryTag();
        //因为在配置文件中开启了手动确认所以要做手动ack
        try {
            //boolean值：false:表示仅确认当前消息消费成功，true:表示当前消息之前所有未被当前消费者确认的消息都消费成功
            channel.basicAck(deliveryTag,false);
        } catch (IOException e) {
            //手动nack
            try {
                //第一个boolean,false:仅拒绝当前消费的消息，true:拒绝当前消息之前所有未被当前消费者确认的消息
                //第二个boolean,指被拒绝的消息是否重新入队
                channel.basicNack(deliveryTag, false,true);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }
}
