package com.meotask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meotask.model.ArticleModelConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 文章模型配置 Mapper
 */
@Mapper
public interface ArticleModelConfigMapper extends BaseMapper<ArticleModelConfig> {

    @Select("SELECT * FROM article_model_configs WHERE article_id = #{articleId} LIMIT 1")
    ArticleModelConfig selectByArticleId(Long articleId);
}



