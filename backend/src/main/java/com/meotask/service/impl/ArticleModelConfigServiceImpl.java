package com.meotask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meotask.dto.ArticleModelConfigDTO;
import com.meotask.dto.SemanticModelDTO;
import com.meotask.mapper.ArticleModelConfigMapper;
import com.meotask.model.ArticleModelConfig;
import com.meotask.service.ArticleModelConfigService;
import com.meotask.service.SemanticModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 文章模型配置服务实现
 */
@Service
@RequiredArgsConstructor
public class ArticleModelConfigServiceImpl implements ArticleModelConfigService {

    private final ArticleModelConfigMapper articleModelConfigMapper;
    private final SemanticModelService semanticModelService;

    @Override
    public ArticleModelConfigDTO getByArticleId(Long articleId) {
        ArticleModelConfig config = articleModelConfigMapper.selectByArticleId(articleId);
        return convertToDTO(config);
    }

    @Override
    @Transactional
    public ArticleModelConfigDTO createDefaultForArticle(Long articleId, Long userId) {
        // 如果已经存在配置，则直接返回
        ArticleModelConfig existing = articleModelConfigMapper.selectByArticleId(articleId);
        if (existing != null) {
            return convertToDTO(existing);
        }

        // 选择默认的语义分割模型和嵌入模型：
        // 简化策略：选择第一个激活的模型，语义/嵌入统一用 semantic_models 中的 active 模型
        List<SemanticModelDTO> activeModels = semanticModelService.getActiveModels();
        Long defaultSemanticModelId = null;
        Long defaultEmbeddingModelId = null;
        if (!activeModels.isEmpty()) {
            SemanticModelDTO first = activeModels.get(0);
            defaultSemanticModelId = first.getId();
            defaultEmbeddingModelId = first.getId();
        }

        ArticleModelConfig config = ArticleModelConfig.builder()
                .articleId(articleId)
                .segmentStrategy("SEMANTIC")
                .fixedTokenSize(512)
                .semanticModelId(defaultSemanticModelId)
                .embeddingModelId(defaultEmbeddingModelId)
                .build();

        articleModelConfigMapper.insert(config);
        return convertToDTO(config);
    }

    @Override
    @Transactional
    public ArticleModelConfigDTO updateForArticle(Long articleId, ArticleModelConfigDTO dto) {
        // 删除旧配置
        QueryWrapper<ArticleModelConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("article_id", articleId);
        articleModelConfigMapper.delete(wrapper);

        ArticleModelConfig config = convertToModel(dto);
        config.setArticleId(articleId);
        articleModelConfigMapper.insert(config);
        return convertToDTO(config);
    }

    private ArticleModelConfigDTO convertToDTO(ArticleModelConfig model) {
        if (model == null) {
            return null;
        }
        ArticleModelConfigDTO dto = new ArticleModelConfigDTO();
        BeanUtils.copyProperties(model, dto);
        return dto;
    }

    private ArticleModelConfig convertToModel(ArticleModelConfigDTO dto) {
        if (dto == null) {
            return null;
        }
        ArticleModelConfig model = new ArticleModelConfig();
        BeanUtils.copyProperties(dto, model);
        return model;
    }
}



