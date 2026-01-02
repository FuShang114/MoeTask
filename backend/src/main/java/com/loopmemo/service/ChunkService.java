package com.loopmemo.service;

import com.loopmemo.dto.ChunkDTO;

import java.util.List;

public interface ChunkService {

    /**
     * 根据文章ID获取该文章的所有分块
     */
    List<ChunkDTO> getChunksByArticleId(Long articleId);
}


