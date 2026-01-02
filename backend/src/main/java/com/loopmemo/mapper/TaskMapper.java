package com.loopmemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.loopmemo.model.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务Mapper接口
 */
@Mapper
public interface TaskMapper extends BaseMapper<Task> {
    
    @Select("SELECT * FROM tasks WHERE user_id = #{userId} ORDER BY scheduled_time ASC")
    List<Task> selectByUserIdOrderByScheduledTimeAsc(Long userId);
    
    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND goal_id IS NULL ORDER BY scheduled_time ASC")
    List<Task> selectByUserIdAndGoalIsNull(Long userId);
    
    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND goal_id = #{goalId} ORDER BY scheduled_time ASC")
    List<Task> selectByUserIdAndGoalId(Long userId, Long goalId);
    
    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND status = #{status} ORDER BY scheduled_time ASC")
    List<Task> selectByUserIdAndStatusOrderByScheduledTimeAsc(Long userId, String status);
    
    // 使用MyBatis-Plus的批量查询方法，在Service层调用selectBatchIds
    
    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND scheduled_time BETWEEN #{startDate} AND #{endDate} ORDER BY scheduled_time ASC")
    List<Task> selectByUserIdAndScheduledTimeBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate);
}

