package com.meotask.service;

import com.meotask.dto.SemanticModelDTO;

import java.util.List;

/**
 * 语义模型服务接口
 */
public interface SemanticModelService {

    /**
     * 获取所有语义模型
     */
    List<SemanticModelDTO> getAllModels();

    /**
     * 获取激活状态的模型
     */
    List<SemanticModelDTO> getActiveModels();

    /**
     * 根据ID获取模型
     */
    SemanticModelDTO getModelById(Long id);

    /**
     * 创建新模型
     */
    SemanticModelDTO createModel(SemanticModelDTO modelDTO);

    /**
     * 更新模型
     */
    SemanticModelDTO updateModel(Long id, SemanticModelDTO modelDTO);

    /**
     * 删除模型
     */
    void deleteModel(Long id);

    /**
     * 激活/停用模型
     */
    SemanticModelDTO toggleModelStatus(Long id);

    /**
     * 测试模型连接
     */
    boolean testModelConnection(Long id);

    /**
     * 根据模型类型获取模型列表
     */
    List<SemanticModelDTO> getModelsByType(String modelType);

    /**
     * 获取第一个激活的模型（若存在）
     */
    default SemanticModelDTO getFirstActiveModel() {
        List<SemanticModelDTO> actives = getActiveModels();
        return actives.isEmpty() ? null : actives.get(0);
    }
}
