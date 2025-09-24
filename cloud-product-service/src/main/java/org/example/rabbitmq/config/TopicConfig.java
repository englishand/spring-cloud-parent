package org.example.rabbitmq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * 主题交换机
 */
@Configuration
public class TopicConfig {

    //队列
    public static final String XIAOMI_NIEW_QUEUE_NAME = "xiaomi.queue";
    public static final String HUAWEI_NIEW_QUEUE_NAME = "huawei.queue";
    public static final String IPHONE_NIEW_QUEUE_NAME = "iphone.queue";
    //交换机名
    public static final String EXCHANGE_TOPIC = "topic_exchange";

    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(EXCHANGE_TOPIC);
    }

    @Bean
    public Queue xiaomiQueue() {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("x-message-ttl", 5000);//配置消息过期时间
        return new Queue(XIAOMI_NIEW_QUEUE_NAME, true, false, false, arguments);
    }

    @Bean
    public Queue huaweiQueue() {
        return new Queue(HUAWEI_NIEW_QUEUE_NAME);
    }

    @Bean
    public Queue iphoneQueue() {
        return new Queue(IPHONE_NIEW_QUEUE_NAME);
    }

    //将交换机与队列绑定，并指定RoutingKey
    @Bean
    public Binding xiaomiBinding() {
        return BindingBuilder.bind(xiaomiQueue()).to(topicExchange())
                //# 表示通配符，将来发送消息的时候，如果消息的 routingKey 是 xiaomi.xxx，那么这个消息就会被转发到 xiaomiNewsQueue 队列上
                .with("xiaomi.#");
    }

    @Bean
    public Binding huaweiBinding() {
        return BindingBuilder.bind(huaweiQueue()).to(topicExchange())
                .with("huawei.#");
    }

    @Bean
    public Binding iphoneBinding() {
        return BindingBuilder.bind(iphoneQueue()).to(topicExchange())
                .with("iphone.#");
    }
}
