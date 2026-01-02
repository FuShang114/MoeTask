package com.loopmemo.service.impl;

import com.loopmemo.dto.ChunkDTO;
import com.loopmemo.mapper.ChunkMapper;
import com.loopmemo.model.Chunk;
import com.loopmemo.service.ChunkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChunkServiceImpl implements ChunkService {

    private final ChunkMapper chunkMapper;

    private ChunkDTO toDTO(Chunk chunk) {
        ChunkDTO dto = new ChunkDTO();
        dto.setId(chunk.getId());
        dto.setChunkIndex(chunk.getChunkIndex());
        dto.setContent(chunk.getContent());
        dto.setChunkHash(chunk.getChunkHash());
        dto.setTotalChunks(chunk.getTotalChunks());
        dto.setArticleId(chunk.getArticleId());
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
}


