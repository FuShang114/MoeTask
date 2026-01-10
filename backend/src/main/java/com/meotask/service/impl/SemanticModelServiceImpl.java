package com.meotask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meotask.dto.SemanticModelDTO;
import com.meotask.mapper.SemanticModelMapper;
import com.meotask.model.SemanticModel;
import com.meotask.service.SemanticModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 语义模型服务实现
 */
@Service
@RequiredArgsConstructor
public class SemanticModelServiceImpl implements SemanticModelService {

    private final SemanticModelMapper semanticModelMapper;

    @Override
    public List<SemanticModelDTO> getAllModels() {
        List<SemanticModel> models = semanticModelMapper.selectList(null);
        return models.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SemanticModelDTO> getActiveModels() {
        List<SemanticModel> models = semanticModelMapper.selectActiveModels();
        return models.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SemanticModelDTO getModelById(Long id) {
        SemanticModel model = semanticModelMapper.selectById(id);
        return model != null ? convertToDTO(model) : null;
    }

    @Override
    @Transactional
    public SemanticModelDTO createModel(SemanticModelDTO modelDTO) {
        // 检查模型名称是否已存在
        QueryWrapper<SemanticModel> wrapper = new QueryWrapper<>();
        wrapper.eq("name", modelDTO.getName());
        if (semanticModelMapper.selectOne(wrapper) != null) {
            throw new IllegalArgumentException("模型名称已存在: " + modelDTO.getName());
        }

        SemanticModel model = convertToModel(modelDTO);
        model.setStatus("inactive"); // 新创建的模型默认为非激活状态
        semanticModelMapper.insert(model);

        return convertToDTO(model);
    }

    @Override
    @Transactional
    public SemanticModelDTO updateModel(Long id, SemanticModelDTO modelDTO) {
        SemanticModel existing = semanticModelMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("模型不存在: " + id);
        }

        // 检查名称是否与其他模型冲突
        QueryWrapper<SemanticModel> wrapper = new QueryWrapper<>();
        wrapper.eq("name", modelDTO.getName()).ne("id", id);
        if (semanticModelMapper.selectOne(wrapper) != null) {
            throw new IllegalArgumentException("模型名称已存在: " + modelDTO.getName());
        }

        SemanticModel model = convertToModel(modelDTO);
        model.setId(id);
        semanticModelMapper.updateById(model);

        return convertToDTO(model);
    }

    @Override
    @Transactional
    public void deleteModel(Long id) {
        SemanticModel model = semanticModelMapper.selectById(id);
        if (model == null) {
            throw new IllegalArgumentException("模型不存在: " + id);
        }

        // 检查是否被配置引用
        // TODO: 检查ChunkStrategyConfig中是否有引用此模型

        semanticModelMapper.deleteById(id);
    }

    @Override
    @Transactional
    public SemanticModelDTO toggleModelStatus(Long id) {
        SemanticModel model = semanticModelMapper.selectById(id);
        if (model == null) {
            throw new IllegalArgumentException("模型不存在: " + id);
        }

        String newStatus = "active".equals(model.getStatus()) ? "inactive" : "active";
        model.setStatus(newStatus);
        semanticModelMapper.updateById(model);

        return convertToDTO(model);
    }

    @Override
    public boolean testModelConnection(Long id) {
        SemanticModel model = semanticModelMapper.selectById(id);
        if (model == null) {
            return false;
        }

        try {
            // 根据模型类型测试连接
            if ("sentence-transformers".equals(model.getModelType())) {
                return testSentenceTransformersConnection(model);
            } else if ("openai".equals(model.getModelType())) {
                return testOpenAIConnection(model);
            } else if ("huggingface".equals(model.getModelType())) {
                return testHuggingFaceConnection(model);
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public List<SemanticModelDTO> getModelsByType(String modelType) {
        List<SemanticModel> models = semanticModelMapper.selectByModelType(modelType);
        return models.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private boolean testSentenceTransformersConnection(SemanticModel model) {
        // TODO: 实现sentence-transformers连接测试
        // 这里可以尝试加载模型或调用API
        return true; // 暂时返回true
    }

    private boolean testOpenAIConnection(SemanticModel model) {
        // TODO: 实现OpenAI API连接测试
        // 发送一个简单的embedding请求
        return true; // 暂时返回true
    }

    private boolean testHuggingFaceConnection(SemanticModel model) {
        // TODO: 实现HuggingFace连接测试
        return true; // 暂时返回true
    }

    private SemanticModelDTO convertToDTO(SemanticModel model) {
        if (model == null) {
            return null;
        }
        SemanticModelDTO dto = new SemanticModelDTO();
        BeanUtils.copyProperties(model, dto);
        return dto;
    }

    private SemanticModel convertToModel(SemanticModelDTO dto) {
        if (dto == null) {
            return null;
        }
        SemanticModel model = new SemanticModel();
        BeanUtils.copyProperties(dto, model);
        return model;
    }
}

