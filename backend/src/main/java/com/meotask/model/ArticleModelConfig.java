package com.meotask.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章模型配置实体，对应表 article_model_configs
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("article_model_configs")
public class ArticleModelConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("article_id")
    private Long articleId;

    @TableField("segment_strategy")
    private String segmentStrategy;

    @TableField("fixed_token_size")
    private Integer fixedTokenSize;

    @TableField("semantic_model_id")
    private Long semanticModelId;

    @TableField("embedding_model_id")
    private Long embeddingModelId;

    @TableField("meta_json")
    private String metaJson;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}



