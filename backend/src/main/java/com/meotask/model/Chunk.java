package com.meotask.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章分块实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chunks")
public class Chunk {
    
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("chunk_index")
    private Integer chunkIndex;

    @TableField("content")
    private String content;

    @TableField("chunk_hash")
    private String chunkHash;

    @TableField("total_chunks")
    private Integer totalChunks;

    @TableField("article_id")
    private Long articleId;

    /**
     * 分割状态：COMPLETED/FAILED
     */
    @TableField("segment_status")
    private String segmentStatus;

    /**
     * 向量化状态：PENDING/PROCESSING/COMPLETED/FAILED
     */
    @TableField("vector_status")
    private String vectorStatus;

    /**
     * 关键词（可选，额外存储，提高可读性）
     */
    @TableField("keywords")
    private String keywords;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    }
