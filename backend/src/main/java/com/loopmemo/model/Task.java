package com.loopmemo.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 任务实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tasks")
public class Task {
    
    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @TableField("title")
    private String title;

    @Size(max = 500)
    @TableField("description")
    private String description;

    @TableField("scheduled_time")
    private LocalDateTime scheduledTime;

    @TableField("completed_time")
    private LocalDateTime completedTime;

    @TableField("deadline")
    private LocalDateTime deadline;

    @TableField("status")
    private TaskStatus status;

    @TableField("user_id")
    private Long userId;

    @TableField("goal_id")
    private Long goalId;

    /**
     * 多父任务依赖关系，存储为逗号分隔的父任务ID字符串，例如 "1,3,5"
     */
    @TableField("parent_task_ids")
    private String parentTaskIds;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 任务状态枚举
     */
    public enum TaskStatus {
        PENDING,
        COMPLETED
    }
}
