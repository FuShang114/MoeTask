package com.loopmemo.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String KNOWLEDGE_FILE_QUEUE = "knowledge-file-processing";

    @Bean
    public Queue knowledgeFileQueue() {
        return new Queue(KNOWLEDGE_FILE_QUEUE, true);
    }
}