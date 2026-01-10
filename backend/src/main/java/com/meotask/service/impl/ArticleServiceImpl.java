package com.meotask.service.impl;


import com.meotask.dto.ArticleDTO;
import com.meotask.mapper.ArticleMapper;
import com.meotask.mapper.TaskMapper;
import com.meotask.mapper.UserMapper;
import com.meotask.mapper.ChunkMapper;
import com.meotask.model.Article;
import com.meotask.model.Task;
import com.meotask.model.User;
import com.meotask.service.ArticleService;
import com.meotask.service.ArticleModelConfigService;
import com.meotask.service.RabbitMQService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章服务实现类
 */
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final TaskMapper taskMapper;
    private final UserMapper userMapper;
    private final ChunkMapper chunkMapper;
    private final ArticleModelConfigService articleModelConfigService;
    private final RabbitMQService rabbitMQService;

    private ArticleDTO convertToDTO(Article article) {
        return ArticleDTO.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .taskId(article.getTaskId())
                .userId(article.getUserId())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .vectorizationStatus(article.getVectorizationStatus())
                .build();
    }

    private Article convertToEntity(ArticleDTO dto) {
        Article article = Article.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .taskId(dto.getTaskId())
                .userId(dto.getUserId())
                .vectorizationStatus(dto.getVectorizationStatus())
                .build();

        // 验证Task和User是否存在
        if (dto.getTaskId() != null) {
            Task task = taskMapper.selectById(dto.getTaskId());
            if (task == null) {
                throw new RuntimeException("Task not found");
            }
        }
        if (dto.getUserId() != null) {
            User user = userMapper.selectById(dto.getUserId());
            if (user == null) {
                throw new RuntimeException("User not found");
        }
        }

        return article;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleDTO createArticle(ArticleDTO articleDTO) {
        // 新建文章默认处于空闲状态，后续由向量化流程更新
        if (articleDTO.getVectorizationStatus() == null) {
            articleDTO.setVectorizationStatus("IDLE");
        }
        Article article = convertToEntity(articleDTO);
        articleMapper.insert(article);

        ArticleDTO createdArticle = convertToDTO(article);

        // 为新文章创建默认的文章模型配置
        try {
            articleModelConfigService.createDefaultForArticle(createdArticle.getId(), createdArticle.getUserId());
        } catch (Exception e) {
            // 记录日志但不影响文章创建
            System.err.println("为新文章创建默认文章模型配置失败: " + e.getMessage());
        }

        return createdArticle;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleDTO updateArticle(Long id, ArticleDTO articleDTO) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new RuntimeException("Article not found");
        }

        article.setTitle(articleDTO.getTitle());
        article.setContent(articleDTO.getContent());
        article.setTaskId(articleDTO.getTaskId());
        article.setUserId(articleDTO.getUserId());

        // 验证Task是否存在
        if (articleDTO.getTaskId() != null) {
            Task task = taskMapper.selectById(articleDTO.getTaskId());
            if (task == null) {
                throw new RuntimeException("Task not found");
            }
        }

        articleMapper.updateById(article);
        return convertToDTO(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        // 1. 删除该文章下的所有 Chunk，避免遗留孤儿分块
        chunkMapper.deleteByArticleId(id);
        // 2. 删除文章本身
        articleMapper.deleteById(id);
        // 3. 通知 Agent 清理该文章在向量库 / 检索索引中的数据
        rabbitMQService.sendArticleVectorDeleteMessage(id);
    }

    @Override
    public ArticleDTO getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new RuntimeException("Article not found");
        }
        return convertToDTO(article);
    }

    @Override
    public List<ArticleDTO> getArticlesByTaskId(Long taskId) {
        return articleMapper.selectByTaskId(taskId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ArticleDTO> getArticlesByUserId(Long userId) {
        return articleMapper.selectByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
