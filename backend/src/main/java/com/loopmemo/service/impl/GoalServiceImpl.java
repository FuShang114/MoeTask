package com.loopmemo.service.impl;

import com.loopmemo.mapper.GoalMapper;
import com.loopmemo.model.Goal;
import com.loopmemo.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 目标服务实现类
 */
@Service
@RequiredArgsConstructor
public class GoalServiceImpl implements GoalService {

    private final GoalMapper goalMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Goal createGoal(Goal goal) {
        if (goal.getStartDate() == null) {
            goal.setStartDate(LocalDateTime.now());
        }
        goalMapper.insert(goal);
        return goal;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Goal updateGoal(Goal goal) {
        goalMapper.updateById(goal);
        return goal;
    }

    @Override
    public Optional<Goal> findById(Long id) {
        Goal goal = goalMapper.selectById(id);
        return Optional.ofNullable(goal);
    }

    @Override
    public List<Goal> findByUserId(Long userId) {
        return goalMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGoal(Long id) {
        goalMapper.deleteById(id);
    }
}
