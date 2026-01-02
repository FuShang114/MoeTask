package com.loopmemo.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChunkDTO {
    private Long id;
    private Integer chunkIndex;
    private String content;
    private String chunkHash;
    private Integer totalChunks;
    private Long articleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

package com.loopmemo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChunkDTO {
    private Long id;
    private Integer chunkIndex;
    private String content;
    private String chunkHash;
    private Integer totalChunks;
    private Long articleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}