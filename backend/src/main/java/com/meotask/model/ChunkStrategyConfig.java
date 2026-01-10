package com.meotask.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 分块策略配置实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chunk_strategy_configs")
public class ChunkStrategyConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("article_id")
    private Long articleId;

    @TableField("segment_strategy")
    private String segmentStrategy;

    @TableField("fixed_token_size")
    private Integer fixedTokenSize;

    @TableField("semantic_model")
    private String semanticModel;

    @TableField("custom_model_id")
    private String customModelId;

    @TableField("milvus_collection")
    private String milvusCollection;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}