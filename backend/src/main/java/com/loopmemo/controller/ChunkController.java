package com.loopmemo.controller;

import com.loopmemo.dto.ChunkDTO;
import com.loopmemo.service.ChunkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chunks")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5176"})
@RequiredArgsConstructor
public class ChunkController {

    private final ChunkService chunkService;

    /**
     * 根据文章ID获取该文章的所有分块
     */
    @GetMapping("/article/{articleId}")
    public ResponseEntity<List<ChunkDTO>> getChunksByArticleId(@PathVariable Long articleId) {
        List<ChunkDTO> chunks = chunkService.getChunksByArticleId(articleId);
        return ResponseEntity.ok(chunks);
    }
}


