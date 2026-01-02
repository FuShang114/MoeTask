package com.loopmemo.dto;

import com.loopmemo.model.Task;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime scheduledTime;
    private LocalDateTime completedTime;
    private LocalDateTime deadline;
    private Task.TaskStatus status;
    private Long userId;
    private Long goalId;
    /**
     * 多父任务依赖：逗号分隔的父任务ID字符串，例如 "1,3,5"
     */
    private String parentTaskIds;
}