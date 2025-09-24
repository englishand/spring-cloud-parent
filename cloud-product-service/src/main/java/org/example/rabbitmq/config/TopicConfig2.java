package org.example.rabbitmq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 测试拒收消息
 */
@Configuration
public class TopicConfig2 {

    //交换机名称
    public static final String exchange_name="topic_config2_exchange";

    //队列名称
    public static final String queue_name="topic_config2_queue";

    @Bean
    public TopicExchange topicExchange2() {
        return new TopicExchange(exchange_name);
    }

    @Bean
    public Queue queue2() {
        return new Queue(queue_name);
    }

    @Bean
    public Binding binding2() {
        return BindingBuilder.bind(queue2()).to(topicExchange2()).with("topic2.#");
    }
}
