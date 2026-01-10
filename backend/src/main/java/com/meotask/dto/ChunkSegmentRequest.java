package com.meotask.dto;

import lombok.Data;

import java.util.List;

/**
 * Agent 分块完成后回传的请求体
 */
@Data
public class ChunkSegmentRequest {

    private Long articleId;

    private List<ChunkDTO> chunks;
}


