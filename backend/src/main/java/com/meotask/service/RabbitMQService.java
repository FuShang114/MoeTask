package com.meotask.service;

import com.meotask.config.RabbitMQConfig;
import com.meotask.mapper.VectorizationMessageMapper;
import com.meotask.model.VectorizationMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitMQService {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQService.class);

    private final RabbitTemplate rabbitTemplate;
    private final VectorizationMessageMapper vectorizationMessageMapper;

    /**
     * 发送文章向量化消息，并记录本地消息表
     *
     * @param articleId   新生成的文章ID
     * @param uploadFileId 关联的上传文件ID
     */
    public void sendKnowledgeFileMessage(Long articleId, Long uploadFileId) {
        String payload = String.valueOf(articleId);
        rabbitTemplate.convertAndSend(RabbitMQConfig.KNOWLEDGE_FILE_QUEUE, payload);

        VectorizationMessage message = VectorizationMessage.builder()
                .uploadFileId(uploadFileId)
                .articleId(articleId)
                .status("SENT")
                .retryCount(0)
                .build();
        vectorizationMessageMapper.insert(message);

        log.info("已发送文章向量化消息并记录本地消息：articleId={}, uploadFileId={}, messageId={}",
                articleId, uploadFileId, message.getId());
    }

    /**
     * 仅发送文章向量化消息，不记录本地消息表
     * 适用于手动“重新分块”等非文件上传场景
     */
    public void sendArticleVectorizationMessageOnly(Long articleId) {
        String payload = String.valueOf(articleId);
        rabbitTemplate.convertAndSend(RabbitMQConfig.KNOWLEDGE_FILE_QUEUE, payload);
        log.info("已发送文章向量化消息（不记录本地消息）：articleId={}", articleId);
    }

    /**
     * 发送 Chunk 重新向量化消息。
     * 消息体为 chunkId，仅用于前端手动触发单个 Chunk 的重新向量化。
     */
    public void sendChunkRevectorMessage(Long chunkId) {
        String payload = String.valueOf(chunkId);
        rabbitTemplate.convertAndSend(RabbitMQConfig.CHUNK_REVECTOR_QUEUE, payload);
        log.info("已发送 Chunk 重新向量化消息：chunkId={}", chunkId);
    }

  /**
   * 发送文章级向量数据清理消息。
   * 用于删除文章时，同步清理该文章在向量数据库 / 检索索引中的数据，避免脏数据。
   */
  public void sendArticleVectorDeleteMessage(Long articleId) {
    String payload = String.valueOf(articleId);
    rabbitTemplate.convertAndSend(RabbitMQConfig.ARTICLE_VECTOR_DELETE_QUEUE, payload);
    log.info("已发送文章向量数据清理消息：articleId={}", articleId);
  }

  /**
   * 发送单个 Chunk 向量数据清理消息。
   * 用于删除 Chunk 时，清理其在向量数据库 / 检索索引中的数据。
   */
  public void sendChunkVectorDeleteMessage(Long chunkId) {
    String payload = String.valueOf(chunkId);
    rabbitTemplate.convertAndSend(RabbitMQConfig.CHUNK_VECTOR_DELETE_QUEUE, payload);
    log.info("已发送 Chunk 向量数据清理消息：chunkId={}", chunkId);
  }
}