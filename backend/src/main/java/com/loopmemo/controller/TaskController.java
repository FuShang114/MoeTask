package com.loopmemo.controller;

import com.loopmemo.dto.TaskDTO;
import com.loopmemo.model.Task;
import com.loopmemo.service.TaskService;
import com.loopmemo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 任务控制器
 */
@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Task>> getTasksByUserId(@PathVariable Long userId) {
        List<Task> tasks = taskService.findByUserIdOrderByScheduledTimeAsc(userId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/user/{userId}/unassigned")
    public ResponseEntity<List<Task>> getUnassignedTasks(@PathVariable Long userId) {
        List<Task> tasks = taskService.findByUserIdAndGoalIsNull(userId);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 根据用户和目标获取该目标下的所有任务（用于前端拓扑图展示）
     */
    @GetMapping("/user/{userId}/goal/{goalId}")
    public ResponseEntity<List<Task>> getTasksByUserIdAndGoal(
            @PathVariable Long userId,
            @PathVariable Long goalId) {
        List<Task> tasks = taskService.findByUserIdAndGoalId(userId, goalId);
        return ResponseEntity.ok(tasks);
    }

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody TaskDTO taskDTO) {
        if (!userService.findById(taskDTO.getUserId()).isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        String parentTaskIds = sanitizeParentTaskIds(taskDTO.getParentTaskIds(), null);

        Task task = Task.builder()
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .scheduledTime(taskDTO.getScheduledTime())
                .deadline(taskDTO.getDeadline())
                .userId(taskDTO.getUserId())
                .goalId(taskDTO.getGoalId())
                .parentTaskIds(parentTaskIds)
                .status(taskDTO.getStatus())
                .build();

        Task createdTask = taskService.createTask(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @RequestBody TaskDTO taskDTO) {
        Task task = taskService.findById(id)
                .orElse(null);
        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found");
        }

        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());
        task.setScheduledTime(taskDTO.getScheduledTime());
        task.setDeadline(taskDTO.getDeadline());
        task.setStatus(taskDTO.getStatus());
        task.setGoalId(taskDTO.getGoalId());
        String parentTaskIds = sanitizeParentTaskIds(taskDTO.getParentTaskIds(), id);
        task.setParentTaskIds(parentTaskIds);

        Task updatedTask = taskService.updateTask(task);
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeTask(@PathVariable Long id) {
        Task completedTask = taskService.markAsCompleted(id);
        if (completedTask == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task not found");
        }
        return ResponseEntity.ok(completedTask);
    }
    
    @PutMapping("/{id}/goal/{goalId}")
    public ResponseEntity<?> addTaskToGoal(@PathVariable Long id, @PathVariable Long goalId) {
        try {
            Task updatedTask = taskService.addTaskToGoal(id, goalId);
            if (updatedTask == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task or goal not found");
            }
            return ResponseEntity.ok(updatedTask);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @PutMapping("/batch/goal/{goalId}")
    public ResponseEntity<?> addTasksToGoal(@PathVariable Long goalId, @RequestBody List<Long> taskIds) {
        try {
            List<Task> updatedTasks = taskService.addTasksToGoal(taskIds, goalId);
            return ResponseEntity.ok(updatedTasks);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 规范化多父任务依赖字符串：
     * - 去掉空白、非法数字、重复ID
     * - 可选：过滤不存在的任务ID
     * - 防止自引用（父任务包含自己）
     */
    private String sanitizeParentTaskIds(String raw, Long selfId) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        String[] parts = trimmed.split(",");
        Set<Long> ids = new LinkedHashSet<>();
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }
            try {
                long value = Long.parseLong(token);
                if (value <= 0) {
                    continue;
                }
                if (selfId != null && value == selfId) {
                    // 不允许任务依赖自身
                    continue;
                }
                ids.add(value);
            } catch (NumberFormatException ignored) {
                // 忽略非法数字
            }
        }

        if (ids.isEmpty()) {
            return null;
        }

        // 过滤不存在的任务ID，增强健壮性
        List<Long> idList = new ArrayList<>(ids);
        List<Task> parents = taskService.findByIds(idList);
        if (parents.isEmpty()) {
            return null;
        }
        Set<Long> existingIds = parents.stream()
                .map(Task::getId)
                .collect(Collectors.toSet());

        List<String> finalIds = idList.stream()
                .filter(existingIds::contains)
                .map(String::valueOf)
                .collect(Collectors.toList());

        if (finalIds.isEmpty()) {
            return null;
        }
        return String.join(",", finalIds);
    }

    @GetMapping("/user/{userId}/date/{date}")
    public ResponseEntity<List<Task>> getTasksByUserIdAndDate(
            @PathVariable Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Task> tasks = taskService.findByUserIdAndDate(userId, date);
        return ResponseEntity.ok(tasks);
    }
}
