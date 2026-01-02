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
 * 目标实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("goals")
public class Goal {
    
    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @TableField("title")
    private String title;

    @Size(max = 1000)
    @TableField("description")
    private String description;

    @TableField("start_date")
    private LocalDateTime startDate;

    @TableField("end_date")
    private LocalDateTime endDate;

    @TableField("user_id")
    private Long userId;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
