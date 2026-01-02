package com.loopmemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.loopmemo.dto.ArticleDTO;
import com.loopmemo.mapper.ArticleMapper;
import com.loopmemo.mapper.TaskMapper;
import com.loopmemo.mapper.UserMapper;
import com.loopmemo.model.Article;
import com.loopmemo.model.Task;
import com.loopmemo.model.User;
import com.loopmemo.service.ArticleService;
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

    private ArticleDTO convertToDTO(Article article) {
        return ArticleDTO.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .taskId(article.getTaskId())
                .userId(article.getUserId())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }

    private Article convertToEntity(ArticleDTO dto) {
        Article article = Article.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .taskId(dto.getTaskId())
                .userId(dto.getUserId())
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
        Article article = convertToEntity(articleDTO);
        articleMapper.insert(article);
        return convertToDTO(article);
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
        articleMapper.deleteById(id);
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
