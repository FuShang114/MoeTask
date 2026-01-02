package com.loopmemo.service;

import com.loopmemo.dto.ArticleDTO;

import java.util.List;

public interface ArticleService {

    ArticleDTO createArticle(ArticleDTO articleDTO);
    ArticleDTO updateArticle(Long id, ArticleDTO articleDTO);
    void deleteArticle(Long id);
    ArticleDTO getArticleById(Long id);
    List<ArticleDTO> getArticlesByTaskId(Long taskId);
    List<ArticleDTO> getArticlesByUserId(Long userId);
}