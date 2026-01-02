package com.loopmemo.service;

import com.loopmemo.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitMQService {
    private final RabbitTemplate rabbitTemplate;

    public void sendKnowledgeFileMessage(String message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.KNOWLEDGE_FILE_QUEUE, message);
    }
}