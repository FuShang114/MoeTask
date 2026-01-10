package com.meotask.controller;

import com.meotask.dto.ArticleModelConfigDTO;
import com.meotask.service.ArticleModelConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 文章模型配置管理
 */
@RestController
@RequestMapping("/api/article-model-config")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5176"})
@RequiredArgsConstructor
public class ArticleModelConfigController {

    private final ArticleModelConfigService articleModelConfigService;

    /**
     * 获取文章配置
     */
    @GetMapping("/article/{articleId}")
    public ResponseEntity<ArticleModelConfigDTO> getArticleConfig(@PathVariable Long articleId) {
        ArticleModelConfigDTO dto = articleModelConfigService.getByArticleId(articleId);
        return ResponseEntity.ok(dto);
    }

    /**
     * 更新文章配置
     */
    @PutMapping("/article/{articleId}")
    public ResponseEntity<ArticleModelConfigDTO> updateArticleConfig(@PathVariable Long articleId,
                                                                     @RequestBody ArticleModelConfigDTO dto) {
        ArticleModelConfigDTO saved = articleModelConfigService.updateForArticle(articleId, dto);
        return ResponseEntity.ok(saved);
    }
}



