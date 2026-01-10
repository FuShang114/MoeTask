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
 * 语义模型实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("semantic_models")
public class SemanticModel {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("model_type")
    private String modelType;

    @TableField("model_name")
    private String modelName;

    @TableField("endpoint_url")
    private String endpointUrl;

    @TableField("api_key")
    private String apiKey;

    @TableField("dimensions")
    private Integer dimensions;

    @TableField("status")
    private String status;

    @TableField("description")
    private String description;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField("last_used_at")
    private LocalDateTime lastUsedAt;
}

