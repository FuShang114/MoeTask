package com.meotask.service.impl;

import com.meotask.dto.ChunkDTO;
import com.meotask.dto.ChunkSegmentRequest;
import com.meotask.mapper.ChunkMapper;
import com.meotask.model.Chunk;
import com.meotask.service.ChunkService;
import com.meotask.service.RabbitMQService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChunkServiceImpl implements ChunkService {

    private final ChunkMapper chunkMapper;
    private final RabbitMQService rabbitMQService;

    private ChunkDTO toDTO(Chunk chunk) {
        ChunkDTO dto = new ChunkDTO();
        dto.setId(chunk.getId());
        dto.setChunkIndex(chunk.getChunkIndex());
        dto.setContent(chunk.getContent());
        dto.setChunkHash(chunk.getChunkHash());
        dto.setTotalChunks(chunk.getTotalChunks());
        dto.setArticleId(chunk.getArticleId());
        dto.setSegmentStatus(chunk.getSegmentStatus());
        dto.setVectorStatus(chunk.getVectorStatus());
        dto.setKeywords(chunk.getKeywords());
        dto.setCreatedAt(chunk.getCreatedAt());
        dto.setUpdatedAt(chunk.getUpdatedAt());
        return dto;
    }

    @Override
    public List<ChunkDTO> getChunksByArticleId(Long articleId) {
        return chunkMapper.selectByArticleId(articleId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ChunkDTO> saveSegments(ChunkSegmentRequest request) {
        // 删除旧的分块，重新写入
        chunkMapper.deleteByArticleId(request.getArticleId());

        List<ChunkDTO> chunks = request.getChunks();
        if (chunks == null || chunks.isEmpty()) {
            return List.of();
        }
        int total = chunks.size();

        for (int i = 0; i < chunks.size(); i++) {
            ChunkDTO dto = chunks.get(i);
            Chunk entity = new Chunk();
            entity.setArticleId(request.getArticleId());
            entity.setChunkIndex(dto.getChunkIndex() != null ? dto.getChunkIndex() : i);
            entity.setContent(dto.getContent());
            entity.setChunkHash(dto.getChunkHash());
            entity.setTotalChunks(dto.getTotalChunks() != null ? dto.getTotalChunks() : total);
            entity.setSegmentStatus(dto.getSegmentStatus() != null ? dto.getSegmentStatus() : "COMPLETED");
            entity.setVectorStatus(dto.getVectorStatus() != null ? dto.getVectorStatus() : "PENDING");
            entity.setKeywords(dto.getKeywords());

            chunkMapper.insert(entity);
            dto.setId(entity.getId());
            dto.setArticleId(entity.getArticleId());
            dto.setTotalChunks(entity.getTotalChunks());
            dto.setSegmentStatus(entity.getSegmentStatus());
            dto.setVectorStatus(entity.getVectorStatus());
        }
        return chunks;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markVectorized(List<Long> chunkIds) {
        if (chunkIds == null || chunkIds.isEmpty()) {
            return;
        }
        for (Long id : chunkIds) {
            Chunk chunk = chunkMapper.selectById(id);
            if (chunk == null) {
                continue;
            }
            chunk.setVectorStatus("COMPLETED");
            chunkMapper.updateById(chunk);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChunkDTO createChunk(Long articleId, ChunkDTO dto) {
        Chunk chunk = new Chunk();
        chunk.setArticleId(articleId);
        // 若前端未指定索引，则追加到末尾
        Integer maxIndex = chunkMapper.selectMaxIndexByArticleId(articleId);
        int nextIndex = (maxIndex != null ? maxIndex + 1 : 0);
        chunk.setChunkIndex(dto.getChunkIndex() != null ? dto.getChunkIndex() : nextIndex);
        chunk.setContent(dto.getContent());
        chunk.setChunkHash(dto.getChunkHash());
        // totalChunks 稍后在 reorder 中统一刷新，这里先占位
        chunk.setTotalChunks(dto.getTotalChunks());
        chunk.setSegmentStatus(dto.getSegmentStatus() != null ? dto.getSegmentStatus() : "COMPLETED");
        chunk.setVectorStatus(dto.getVectorStatus() != null ? dto.getVectorStatus() : "PENDING");
        chunk.setKeywords(dto.getKeywords());

        chunkMapper.insert(chunk);
        return toDTO(chunk);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChunkDTO updateChunk(Long id, ChunkDTO dto) {
        Chunk chunk = chunkMapper.selectById(id);
        if (chunk == null) {
            return null;
        }
        if (dto.getContent() != null) {
            chunk.setContent(dto.getContent());
        }
        if (dto.getKeywords() != null) {
            chunk.setKeywords(dto.getKeywords());
        }
        if (dto.getChunkIndex() != null) {
            chunk.setChunkIndex(dto.getChunkIndex());
        }
        chunkMapper.updateById(chunk);
        return toDTO(chunk);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChunk(Long id) {
        Chunk chunk = chunkMapper.selectById(id);
        if (chunk == null) {
            return;
        }
        Long articleId = chunk.getArticleId();
        chunkMapper.deleteById(id);
        // 删除后重新刷新该文章下所有 chunk 的 index 与 total
        reorderChunks(articleId, null);
    // 通知 Agent 清理该 Chunk 在向量库 / 检索索引中的数据
    rabbitMQService.sendChunkVectorDeleteMessage(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reorderChunks(Long articleId, List<Long> orderedIds) {
        List<Chunk> list = chunkMapper.selectByArticleId(articleId);
        if (list == null || list.isEmpty()) {
            return;
        }
        // 如未传 orderedIds，则按当前顺序重新规范化索引与总数
        if (orderedIds == null || orderedIds.isEmpty()) {
            int total = list.size();
            for (int i = 0; i < list.size(); i++) {
                Chunk c = list.get(i);
                c.setChunkIndex(i);
                c.setTotalChunks(total);
                chunkMapper.updateById(c);
            }
            return;
        }
        // 根据 orderedIds 设置新的 chunkIndex，并刷新 totalChunks
        int total = orderedIds.size();
        for (int i = 0; i < orderedIds.size(); i++) {
            Long id = orderedIds.get(i);
            Chunk c = chunkMapper.selectById(id);
            if (c == null || !articleId.equals(c.getArticleId())) {
                continue;
            }
            c.setChunkIndex(i);
            c.setTotalChunks(total);
            chunkMapper.updateById(c);
        }
    }
}


