package com.meotask.service;

import com.meotask.dto.ArticleModelConfigDTO;

/**
 * 文章模型配置服务
 */
public interface ArticleModelConfigService {

    /**
     * 根据文章ID获取文章配置（若不存在则返回 null）
     */
    ArticleModelConfigDTO getByArticleId(Long articleId);

    /**
     * 为文章创建默认配置（在文章创建后调用）
     */
    ArticleModelConfigDTO createDefaultForArticle(Long articleId, Long userId);

    /**
     * 更新文章配置（前端配置页调用）
     */
    ArticleModelConfigDTO updateForArticle(Long articleId, ArticleModelConfigDTO dto);
}



