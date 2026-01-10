package com.meotask.controller;

import com.meotask.dto.SemanticModelDTO;
import com.meotask.service.SemanticModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 语义模型管理控制器
 */
@RestController
@RequestMapping("/api/semantic-models")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5176"})
@RequiredArgsConstructor
public class SemanticModelController {

    private final SemanticModelService semanticModelService;

    /**
     * 获取所有语义模型
     */
    @GetMapping
    public ResponseEntity<List<SemanticModelDTO>> getAllModels() {
        List<SemanticModelDTO> models = semanticModelService.getAllModels();
        return ResponseEntity.ok(models);
    }

    /**
     * 获取激活状态的模型
     */
    @GetMapping("/active")
    public ResponseEntity<List<SemanticModelDTO>> getActiveModels() {
        List<SemanticModelDTO> models = semanticModelService.getActiveModels();
        return ResponseEntity.ok(models);
    }

    /**
     * 根据模型类型获取模型
     */
    @GetMapping("/type/{modelType}")
    public ResponseEntity<List<SemanticModelDTO>> getModelsByType(@PathVariable String modelType) {
        List<SemanticModelDTO> models = semanticModelService.getModelsByType(modelType);
        return ResponseEntity.ok(models);
    }

    /**
     * 根据ID获取模型详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<SemanticModelDTO> getModelById(@PathVariable Long id) {
        SemanticModelDTO model = semanticModelService.getModelById(id);
        if (model == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(model);
    }

    /**
     * 创建新模型
     */
    @PostMapping
    public ResponseEntity<SemanticModelDTO> createModel(@RequestBody SemanticModelDTO modelDTO) {
        try {
            SemanticModelDTO created = semanticModelService.createModel(modelDTO);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 更新模型
     */
    @PutMapping("/{id}")
    public ResponseEntity<SemanticModelDTO> updateModel(@PathVariable Long id, @RequestBody SemanticModelDTO modelDTO) {
        try {
            SemanticModelDTO updated = semanticModelService.updateModel(id, modelDTO);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 删除模型
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModel(@PathVariable Long id) {
        try {
            semanticModelService.deleteModel(id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 激活/停用模型
     */
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<SemanticModelDTO> toggleModelStatus(@PathVariable Long id) {
        try {
            SemanticModelDTO updated = semanticModelService.toggleModelStatus(id);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 测试模型连接
     */
    @PostMapping("/{id}/test-connection")
    public ResponseEntity<Map<String, Object>> testModelConnection(@PathVariable Long id) {
        boolean success = semanticModelService.testModelConnection(id);
        return ResponseEntity.ok(Map.of(
            "success", success,
            "message", success ? "连接测试成功" : "连接测试失败"
        ));
    }
}