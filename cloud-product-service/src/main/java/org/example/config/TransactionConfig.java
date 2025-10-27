package org.example.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 事务配置类
 */
@Configuration
@EnableTransactionManagement
public class TransactionConfig {
    // 启用事务管理
}
