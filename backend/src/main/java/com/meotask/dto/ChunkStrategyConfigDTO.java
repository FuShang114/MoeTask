package com.meotask.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 分块策略配置DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChunkStrategyConfigDTO {
    private Long id;
    private Long userId;
    private Long articleId;
    private String segmentStrategy;
    private Integer fixedTokenSize;
    private String semanticModel;
    private String customModelId;
    private String milvusCollection;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}