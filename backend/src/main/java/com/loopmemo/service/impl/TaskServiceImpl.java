package com.loopmemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.loopmemo.mapper.TaskMapper;
import com.loopmemo.model.Goal;
import com.loopmemo.model.Task;
import com.loopmemo.service.GoalService;
import com.loopmemo.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 任务服务实现类
 */
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final GoalService goalService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task createTask(Task task) {
        if (task.getStatus() == null) {
            task.setStatus(Task.TaskStatus.PENDING);
        }
        taskMapper.insert(task);
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task updateTask(Task task) {
        taskMapper.updateById(task);
        return task;
    }

    @Override
    public Optional<Task> findById(Long id) {
        Task task = taskMapper.selectById(id);
        return Optional.ofNullable(task);
    }

    @Override
    public List<Task> findByUserId(Long userId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getUserId, userId);
        wrapper.orderByAsc(Task::getScheduledTime);
        return taskMapper.selectList(wrapper);
    }

    @Override
    public List<Task> findByUserIdAndGoalIsNull(Long userId) {
        return taskMapper.selectByUserIdAndGoalIsNull(userId);
    }

    @Override
    public List<Task> findByUserIdAndGoalId(Long userId, Long goalId) {
        return taskMapper.selectByUserIdAndGoalId(userId, goalId);
    }

    @Override
    public List<Task> findByUserIdOrderByScheduledTimeAsc(Long userId) {
        return taskMapper.selectByUserIdOrderByScheduledTimeAsc(userId);
    }

    @Override
    public List<Task> findByUserIdAndStatusOrderByScheduledTimeAsc(Long userId, Task.TaskStatus status) {
        return taskMapper.selectByUserIdAndStatusOrderByScheduledTimeAsc(userId, status.name());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        taskMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task markAsCompleted(Long id) {
        Task task = taskMapper.selectById(id);
        if (task != null) {
            task.setStatus(Task.TaskStatus.COMPLETED);
            task.setCompletedTime(LocalDateTime.now());
            taskMapper.updateById(task);
            return task;
        }
        return null;
    }
    
    @Override
    public List<Task> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        return taskMapper.selectBatchIds(ids);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task addTaskToGoal(Long taskId, Long goalId) {
        Task task = taskMapper.selectById(taskId);
        Optional<Goal> goalOptional = goalService.findById(goalId);
        
        if (task != null && goalOptional.isPresent()) {
            Goal goal = goalOptional.get();
            
            // 确保任务和目标属于同一个用户
            if (!task.getUserId().equals(goal.getUserId())) {
                throw new IllegalArgumentException("Task and goal must belong to the same user");
            }
            
            task.setGoalId(goalId);
            taskMapper.updateById(task);
            return task;
        }
        return null;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Task> addTasksToGoal(List<Long> taskIds, Long goalId) {
        List<Task> tasks = findByIds(taskIds);
        Optional<Goal> goalOptional = goalService.findById(goalId);
        
        if (goalOptional.isPresent() && !tasks.isEmpty()) {
            Goal goal = goalOptional.get();
            Long userId = goal.getUserId();
            
            // 确保所有任务都属于同一个用户
            boolean allTasksBelongToUser = tasks.stream()
                    .allMatch(task -> task.getUserId().equals(userId));
                
            if (!allTasksBelongToUser) {
                throw new IllegalArgumentException("All tasks must belong to the same user as the goal");
            }
            
            // 将所有任务添加到目标
            tasks.forEach(task -> task.setGoalId(goalId));
            tasks.forEach(taskMapper::updateById);
            return tasks;
        }
        return new ArrayList<>();
    }

    @Override
    public List<Task> findByUserIdAndScheduledTimeBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return taskMapper.selectByUserIdAndScheduledTimeBetween(userId, startDate, endDate);
    }

    @Override
    public List<Task> findByUserIdAndDate(Long userId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        return taskMapper.selectByUserIdAndScheduledTimeBetween(userId, start, end);
    }
}
