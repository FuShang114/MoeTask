package com.meotask.controller;

import com.meotask.dto.ChunkDTO;
import com.meotask.dto.ChunkSegmentRequest;
import com.meotask.service.ChunkService;
import com.meotask.service.RabbitMQService;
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
    private final RabbitMQService rabbitMQService;

    /**
     * 根据文章ID获取该文章的所有分块
     */
    @GetMapping("/article/{articleId}")
    public ResponseEntity<List<ChunkDTO>> getChunksByArticleId(@PathVariable Long articleId) {
        List<ChunkDTO> chunks = chunkService.getChunksByArticleId(articleId);
        return ResponseEntity.ok(chunks);
    }

    /**
     * Agent 回传分块结果，保存到数据库
     */
    @PostMapping("/article/{articleId}/segment")
    public ResponseEntity<List<ChunkDTO>> saveSegments(@PathVariable Long articleId,
                                                       @RequestBody ChunkSegmentRequest request) {
        request.setArticleId(articleId);
        List<ChunkDTO> saved = chunkService.saveSegments(request);
        return ResponseEntity.ok(saved);
    }

    /**
     * 标记一批 chunk 已完成向量化
     */
    @PostMapping("/vectorized")
    public ResponseEntity<Void> markVectorized(@RequestBody List<Long> chunkIds) {
        chunkService.markVectorized(chunkIds);
        return ResponseEntity.noContent().build();
    }

    /**
     * 手动触发某篇文章的重新分块与向量化（发送 MQ 消息）
     */
    @PostMapping("/article/{articleId}/resegment")
    public ResponseEntity<Void> resegmentArticle(@PathVariable Long articleId) {
        rabbitMQService.sendArticleVectorizationMessageOnly(articleId);
        return ResponseEntity.accepted().build();
    }

    /**
     * 仅重新向量化指定的一个 Chunk（不重新分块），通过 MQ 通知 Agent。
     */
    @PostMapping("/{id}/revector")
    public ResponseEntity<Void> revectorChunk(@PathVariable Long id) {
        rabbitMQService.sendChunkRevectorMessage(id);
        return ResponseEntity.accepted().build();
    }

    /**
     * 前端手动新增一个 chunk（例如用户在 UI 中拆分 / 合并后新增的一段）。
     */
    @PostMapping("/article/{articleId}")
    public ResponseEntity<ChunkDTO> createChunk(@PathVariable Long articleId,
                                                @RequestBody ChunkDTO dto) {
        ChunkDTO created = chunkService.createChunk(articleId, dto);
        // 规范化该文章下的索引与总数
        chunkService.reorderChunks(articleId, null);
        return ResponseEntity.ok(created);
    }

    /**
     * 更新单个 chunk 的内容（用于前端编辑弹窗）。
     */
    @PutMapping("/{id}")
    public ResponseEntity<ChunkDTO> updateChunk(@PathVariable Long id,
                                                @RequestBody ChunkDTO dto) {
        ChunkDTO updated = chunkService.updateChunk(id, dto);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除单个 chunk。
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChunk(@PathVariable Long id) {
        chunkService.deleteChunk(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 根据前端拖拽结果，保存某篇文章下 chunk 的展示顺序。
     */
    @PutMapping("/article/{articleId}/reorder")
    public ResponseEntity<Void> reorderChunks(@PathVariable Long articleId,
                                              @RequestBody List<Long> orderedIds) {
        chunkService.reorderChunks(articleId, orderedIds);
        return ResponseEntity.noContent().build();
    }
}


