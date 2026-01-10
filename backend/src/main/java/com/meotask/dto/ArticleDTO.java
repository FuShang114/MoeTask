package com.meotask.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDTO {
    private Long id;
    private String title;
    private String content;
    private Long taskId;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  /**
   * 向量化/分块状态（后端内部状态机，前端可只读展示）：
   * IDLE/SEGMENTING/VECTORING/DELETING/FAILED 等。
   */
  private String vectorizationStatus;
}
