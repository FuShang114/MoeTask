package com.loopmemo.service;

import com.loopmemo.model.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskService {
    Task createTask(Task task);
    Task updateTask(Task task);
    Optional<Task> findById(Long id);
    List<Task> findByIds(List<Long> ids);
    List<Task> findByUserId(Long userId);
    List<Task> findByUserIdAndGoalIsNull(Long userId);
    List<Task> findByUserIdAndGoalId(Long userId, Long goalId);
    List<Task> findByUserIdOrderByScheduledTimeAsc(Long userId);
    List<Task> findByUserIdAndStatusOrderByScheduledTimeAsc(Long userId, Task.TaskStatus status);
    List<Task> findByUserIdAndScheduledTimeBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    List<Task> findByUserIdAndDate(Long userId, LocalDate date);
    void deleteTask(Long id);
    Task markAsCompleted(Long id);
    Task addTaskToGoal(Long taskId, Long goalId);
    List<Task> addTasksToGoal(List<Long> taskIds, Long goalId);
}