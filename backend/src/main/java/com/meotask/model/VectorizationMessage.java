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
 * 向量化本地消息表实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("vectorization_messages")
public class VectorizationMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("upload_file_id")
    private Long uploadFileId;

    @TableField("article_id")
    private Long articleId;

    /**
     * SENT / RETRYING / SUCCESS / FAILED
     */
    @TableField("status")
    private String status;

    @TableField("retry_count")
    private Integer retryCount;

    @TableField("last_retry_time")
    private LocalDateTime lastRetryTime;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}


