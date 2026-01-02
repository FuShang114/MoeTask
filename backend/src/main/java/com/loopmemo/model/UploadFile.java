package com.loopmemo.model;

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

    @TableField("vectorization_status")
    private String vectorizationStatus = "pending"; // pending, processing, success, failed

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    }
