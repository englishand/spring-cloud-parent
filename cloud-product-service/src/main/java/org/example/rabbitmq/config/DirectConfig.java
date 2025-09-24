package org.example.rabbitmq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class DirectConfig {

    //定义队列
    public static final String myQueueName02 = "myQueue02";
    public static final String myQueueName03 = "myQueue03";
    //定义交换机的名字
    public static final String EXCHANGE_DIRECT = "direct_exchange";

    @Bean
    Queue myQueue02 (){
        return new Queue(myQueueName02);
    }

    @Bean
    Queue myQueue03 (){
        return new Queue(myQueueName03);
    }

    @Bean
    DirectExchange directExchange(){
        /**
         * 1.交换机的名字
         * 2.交换机是否持久化
         * 3.没有队列的时候，交换机是否自动化删除
         */
        return new DirectExchange(EXCHANGE_DIRECT,true,false);
    }

    @Bean
    Binding binding02(){
        //将myqueue02和交换机绑定
        return BindingBuilder.bind(myQueue02()).to(directExchange())
                //为这个binding设置一个routingKey,将来消息发送的时候，会携带一个routingKey,这个消息到达交换机之后，会自动将这个消息
                //路由到与之同名的队列
                .with(myQueueName02);
    }

    @Bean
    Binding binding03(){
        return BindingBuilder.bind(myQueue03()).to(directExchange()).with(myQueueName03);
    }
}
