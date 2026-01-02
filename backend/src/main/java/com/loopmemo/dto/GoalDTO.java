package com.loopmemo.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GoalDTO {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long userId;
}