package com.loopmemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.loopmemo.model.Goal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 目标Mapper接口
 */
@Mapper
public interface GoalMapper extends BaseMapper<Goal> {
    
    @Select("SELECT * FROM goals WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Goal> selectByUserId(Long userId);
}

