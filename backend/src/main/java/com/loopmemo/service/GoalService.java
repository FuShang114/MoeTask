package com.loopmemo.service;

import com.loopmemo.model.Goal;

import java.util.List;
import java.util.Optional;

public interface GoalService {
    Goal createGoal(Goal goal);
    Goal updateGoal(Goal goal);
    Optional<Goal> findById(Long id);
    List<Goal> findByUserId(Long userId);
    void deleteGoal(Long id);
}