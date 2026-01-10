package com.meotask.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 上传文件实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("upload_files")
public class UploadFile {
    
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的任务 ID（可为空，表示非任务上下文的上传）
     */
    @TableField("task_id")
    private Long taskId;

    /**
     * 关联生成的文章 ID（文件转文章后填充）
     */
    @TableField("article_id")
    private Long articleId;

    @TableField("file_identifier")
    private String fileIdentifier;

    @TableField("file_name")
    private String fileName;

    @TableField("file_type")
    private String fileType;

    @TableField("file_size")
    private Long fileSize;

    @TableField("file_hash")
    private String fileHash;

    @TableField("total_chunks")
    private Integer totalChunks;

    @TableField("uploaded_chunks")
    private Integer uploadedChunks;

    @TableField("is_completed")
    private Boolean isCompleted;

    @TableField("storage_path")
    private String storagePath;

    /**
     * 文件处理状态：
     * uploaded  - 已完成上传但尚未开始文本转换
     * converting - 正在进行文本转换
     * converted - 已完成文本转换并生成文章
     * failed    - 文本转换失败
     */
    @TableField("status")
    private String status;

    @TableField("vectorization_status")
    private String vectorizationStatus = "pending"; // pending, processing, success, failed

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    }
