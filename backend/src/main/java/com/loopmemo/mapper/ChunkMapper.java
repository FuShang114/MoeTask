package com.loopmemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.loopmemo.model.Chunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文章分块Mapper接口
 */
@Mapper
public interface ChunkMapper extends BaseMapper<Chunk> {
    
    @Select("SELECT * FROM chunks WHERE article_id = #{articleId} ORDER BY chunk_index ASC")
    List<Chunk> selectByArticleId(Long articleId);
}

