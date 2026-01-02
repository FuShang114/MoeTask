package com.loopmemo.dto;

import lombok.Data;
import java.util.List;

@Data
public class KnowledgeBaseDTO {
    private Long id;
    private String name;
    private String description;
    private Boolean isGlobal = false;
    private Long userId;
    private Long goalId;
    private List<KnowledgeFileDTO> files;
    private List<ArticleDTO> articles;
}
