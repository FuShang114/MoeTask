package com.meotask.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 语义模型DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SemanticModelDTO {
    private Long id;
    private String name;
    private String modelType; // 如: "sentence-transformers", "openai", "huggingface"
    private String modelName; // 如: "all-MiniLM-L6-v2", "text-embedding-ada-002"
    private String endpointUrl; // API端点URL
    private String apiKey; // API密钥（加密存储）
    private Integer dimensions; // 向量维度
    private String status; // "active", "inactive", "error"
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastUsedAt;
}