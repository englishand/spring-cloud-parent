package org.example.config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.transaction.RabbitTransactionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * rabbitmq开始事务机制的配置类，不能与 发送发确认机制同时使用
 */
//@Configuration
public class TransactionManagerConfig {

    /**
     * 事务管理器
     * @param connectionFactory
     * @return
     */
//    @Bean
    RabbitTransactionManager transactionManager(ConnectionFactory connectionFactory) {
        return new RabbitTransactionManager(connectionFactory);
    }
}
