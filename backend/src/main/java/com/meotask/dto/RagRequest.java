package com.meotask.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RAG请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RagRequest {
    private String query;
    private Integer userId;
    private Integer topK = 5;
}

