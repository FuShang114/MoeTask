package com.meotask.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 上传文件DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadFileDTO {
    private Long id;
    private String fileIdentifier;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String status;
    private String storagePath;
    private String fileHash;
    private Long uploadUserId;
    private String chunkUploadId;
    private Integer totalChunks;
    private Integer uploadedChunks;
    private Boolean completed;
    private String vectorizationStatus;
    private Long taskId;
    private Long articleId;
}
