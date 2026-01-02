package com.loopmemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.loopmemo.model.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文章Mapper接口
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    
    @Select("SELECT * FROM articles WHERE task_id = #{taskId} ORDER BY created_at DESC")
    List<Article> selectByTaskId(Long taskId);
    
    @Select("SELECT * FROM articles WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Article> selectByUserId(Long userId);
    
    @Select("SELECT * FROM articles WHERE task_id = #{taskId} AND user_id = #{userId} ORDER BY created_at DESC")
    List<Article> selectByTaskIdAndUserId(Long taskId, Long userId);
}

