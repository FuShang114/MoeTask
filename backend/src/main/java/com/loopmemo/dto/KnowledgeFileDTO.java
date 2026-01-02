package com.loopmemo.dto;

import lombok.Data;

@Data
public class KnowledgeFileDTO {
    private Long id;
    private String filename;
    private String originalFilename;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Long knowledgeBaseId;
}
