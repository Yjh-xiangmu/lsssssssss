package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Article;

public interface ArticleService {
    /**
     * 获取资讯列表（支持关键词搜索）
     */
    Page<Article> getArticleList(Integer articleType, String keyword, Integer pageNum, Integer pageSize);

    /**
     * 获取资讯列表（不支持关键词搜索，兼容旧接口）
     */
    Page<Article> getArticleList(Integer articleType, Integer pageNum, Integer pageSize);

    /**
     * 获取资讯详情（含浏览量+1）
     */
    Article getArticleById(Long id);

    /**
     * 发布资讯
     */
    String addArticle(Article article);

    /**
     * 修改资讯
     */
    String updateArticle(Article article);

    /**
     * 删除资讯
     */
    String deleteArticle(Long id);
}
