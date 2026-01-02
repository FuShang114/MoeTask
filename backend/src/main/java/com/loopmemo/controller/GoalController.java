package com.loopmemo.controller;

import com.loopmemo.dto.GoalDTO;
import com.loopmemo.model.Goal;
import com.loopmemo.service.GoalService;
import com.loopmemo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 目标控制器
 */
@RestController
@RequestMapping("/api/goals")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;
    private final UserService userService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Goal>> getGoalsByUserId(@PathVariable Long userId) {
        List<Goal> goals = goalService.findByUserId(userId);
        return ResponseEntity.ok(goals);
    }

    @PostMapping
    public ResponseEntity<?> createGoal(@RequestBody GoalDTO goalDTO) {
        if (!userService.findById(goalDTO.getUserId()).isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        Goal goal = Goal.builder()
                .title(goalDTO.getTitle())
                .description(goalDTO.getDescription())
                .startDate(goalDTO.getStartDate())
                .endDate(goalDTO.getEndDate())
                .userId(goalDTO.getUserId())
                .build();

        Goal createdGoal = goalService.createGoal(goal);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdGoal);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateGoal(@PathVariable Long id, @RequestBody GoalDTO goalDTO) {
        Goal goal = goalService.findById(id)
                .orElse(null);
        if (goal == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Goal not found");
        }

        goal.setTitle(goalDTO.getTitle());
        goal.setDescription(goalDTO.getDescription());
        goal.setStartDate(goalDTO.getStartDate());
        goal.setEndDate(goalDTO.getEndDate());

        Goal updatedGoal = goalService.updateGoal(goal);
        return ResponseEntity.ok(updatedGoal);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGoal(@PathVariable Long id) {
        goalService.deleteGoal(id);
        return ResponseEntity.ok().build();
    }
}
