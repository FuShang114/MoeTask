package com.meotask.service;

import com.meotask.dto.ChunkDTO;
import com.meotask.dto.ChunkSegmentRequest;

import java.util.List;

public interface ChunkService {

    /**
     * 根据文章ID获取该文章的所有分块
     */
    List<ChunkDTO> getChunksByArticleId(Long articleId);

    /**
     * Agent 传入分块结果，保存到数据库（分割事务）
     */
    List<ChunkDTO> saveSegments(ChunkSegmentRequest request);

    /**
     * 标记一批 chunk 已完成向量化
     */
    void markVectorized(List<Long> chunkIds);

    /**
     * 手动新增一个 chunk（用于前端编辑界面）。
     */
    ChunkDTO createChunk(Long articleId, ChunkDTO dto);

    /**
     * 更新单个 chunk 的内容、关键词等信息。
     */
    ChunkDTO updateChunk(Long id, ChunkDTO dto);

    /**
     * 删除单个 chunk。
     */
    void deleteChunk(Long id);

    /**
     * 根据前端拖拽结果，持久化某篇文章下 chunk 的展示顺序。
     * orderedIds 为该文章下 chunk 的新顺序（从 0 开始递增 chunkIndex）。
     */
    void reorderChunks(Long articleId, List<Long> orderedIds);
}


