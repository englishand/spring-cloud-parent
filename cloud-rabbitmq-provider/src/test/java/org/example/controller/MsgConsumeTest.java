package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.config.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
@ActiveProfiles("dev")
public class MsgConsumeTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
//    @Transactional //开始事务注解
    public void helloConsume(){
        //开始事务模式
//        rabbitTemplate.setChannelTransacted(true);
        for (int i = 0; i < 10; i++) {
            if (i==9){
//                int num = i/0;
            }
            rabbitTemplate.convertAndSend(HelloWorldConfig.HELLO_WORLD_QUEUE_NAME, "hello///"+i);
        }

    }

    @Test
    public void directConsume(){
        for (int i = 0; i < 10; i++) {
//            rabbitTemplate.convertAndSend(DirectConfig.myQueueName02, "hello queue2///"+i);
            rabbitTemplate.convertAndSend(DirectConfig.myQueueName03, "hello queue3///"+i);
        }
    }

    @Test
    public void topicConsume(){
        for (int i = 0; i < 10; i++) {
            if (i%2==0){
                rabbitTemplate.convertAndSend(TopicConfig.EXCHANGE_TOPIC,"iphone.news", "hello iphone///"+i);
            } else if (i == 3) {
                //单条消息设置过期时间
                Message message = MessageBuilder.withBody("hello huawei 我要测试单条记录过期".getBytes())
                        .setExpiration("10000").build();//10秒的过期时间
                rabbitTemplate.convertAndSend(TopicConfig.EXCHANGE_TOPIC, "huawei.news",message);
            }else {
                //队列消息设置过期时间,如果出现异常需要删除队列
                Message message = MessageBuilder.withBody(("hello xiaomi///"+i).getBytes())
                        .setDeliveryMode(MessageDeliveryMode.PERSISTENT)//消息持久化存磁盘
                                .build();
                rabbitTemplate.convertAndSend(TopicConfig.EXCHANGE_TOPIC, "xiaomi.news",message);
            }

        }
    }

    /**
     * 测试回调
     */
    @Test
    public void callbackConsume(){
        for (int i = 0; i < 10; i++) {
            if (i==9){
//                int c = i/0;
            }
            rabbitTemplate.convertAndSend(RabbitCallbackConfig.exchange_name,
                    RabbitCallbackConfig.queue_name,
                    ("hello callback/"+i+new Date().getTime()).getBytes(),
                    new CorrelationData(UUID.randomUUID().toString()));
        }

    }

    /**
     * 测试拒收消息
     */
    @Test
    public void TopicConsume2(){
        for (int i = 0; i < 9; i++) {
            Message message = MessageBuilder.withBody(("hello xiaomi///"+i).getBytes())
                    .setMessageId(UUID.randomUUID().toString())
                    .build();
            rabbitTemplate.convertAndSend(TopicConfig2.exchange_name,"topic2.test", message);
        }
    }
}
