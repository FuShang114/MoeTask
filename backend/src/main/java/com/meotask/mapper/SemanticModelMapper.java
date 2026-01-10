package com.meotask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meotask.model.SemanticModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 语义模型 Mapper
 */
@Mapper
public interface SemanticModelMapper extends BaseMapper<SemanticModel> {

    @Select("SELECT * FROM semantic_models WHERE status = 'active' ORDER BY created_at DESC")
    List<SemanticModel> selectActiveModels();

    @Select("SELECT * FROM semantic_models WHERE model_type = #{modelType} AND status = 'active'")
    List<SemanticModel> selectByModelType(String modelType);

    @Update("UPDATE semantic_models SET last_used_at = NOW() WHERE id = #{id}")
    void updateLastUsedTime(Long id);
}

