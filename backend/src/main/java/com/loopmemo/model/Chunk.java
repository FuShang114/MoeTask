package com.loopmemo.model;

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

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    }
