package com.meotask.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章模型配置 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleModelConfigDTO {

    private Long id;

    private Long articleId;

    private String segmentStrategy;

    private Integer fixedTokenSize;

    private Long semanticModelId;

    private Long embeddingModelId;

    private String metaJson;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}



