package com.meotask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meotask.model.ChunkStrategyConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 分块策略配置 Mapper
 */
@Mapper
public interface ChunkStrategyConfigMapper extends BaseMapper<ChunkStrategyConfig> {

    @Select("SELECT * FROM chunk_strategy_configs WHERE user_id = #{userId} AND article_id IS NULL LIMIT 1")
    ChunkStrategyConfig selectUserDefault(Long userId);

    @Select("SELECT * FROM chunk_strategy_configs WHERE user_id = #{userId} AND article_id = #{articleId} LIMIT 1")
    ChunkStrategyConfig selectArticleConfig(Long userId, Long articleId);
}





