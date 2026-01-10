package com.meotask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.meotask.dto.ChunkStrategyConfigDTO;
import com.meotask.mapper.ChunkStrategyConfigMapper;
import com.meotask.mapper.ArticleMapper;
import com.meotask.model.ChunkStrategyConfig;
import com.meotask.model.Article;
import com.meotask.service.ChunkStrategyConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 分块策略配置服务实现
 */
// 旧的 ChunkStrategyConfigServiceImpl 已废弃，保留空实现以兼容现有 Bean 引用
@Service
@RequiredArgsConstructor
public class ChunkStrategyConfigServiceImpl implements ChunkStrategyConfigService {
}