package com.meotask.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    /**
     * 文章级向量化队列：消息体为 articleId
     */
    public static final String KNOWLEDGE_FILE_QUEUE = "knowledge-file-processing";

    /**
     * Chunk 重新向量化队列：消息体为 chunkId
     */
    public static final String CHUNK_REVECTOR_QUEUE = "chunk-revectorization";

  /**
   * 文章级向量数据清理队列：消息体为 articleId
   * 用于在删除文章或需要修复时，通知 Agent 清理该文章在向量库 / 索引中的数据。
   */
  public static final String ARTICLE_VECTOR_DELETE_QUEUE = "article-vector-delete";

  /**
   * Chunk 级向量数据清理队列：消息体为 chunkId
   * 用于在删除单个 Chunk 时，清理其在向量库 / 索引中的数据。
   */
  public static final String CHUNK_VECTOR_DELETE_QUEUE = "chunk-vector-delete";

    @Bean
    public Queue knowledgeFileQueue() {
        return new Queue(KNOWLEDGE_FILE_QUEUE, true);
    }

    @Bean
    public Queue chunkRevectorQueue() {
        return new Queue(CHUNK_REVECTOR_QUEUE, true);
    }

  @Bean
  public Queue articleVectorDeleteQueue() {
    return new Queue(ARTICLE_VECTOR_DELETE_QUEUE, true);
  }

  @Bean
  public Queue chunkVectorDeleteQueue() {
    return new Queue(CHUNK_VECTOR_DELETE_QUEUE, true);
  }
}