package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.volunteer.volunteersystem.Entity.Article;
import com.volunteer.volunteersystem.mapper.ArticleMapper;
import com.volunteer.volunteersystem.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public Page<Article> getArticleList(Integer articleType, String keyword, Integer pageNum, Integer pageSize) {
        Page<Article> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();

        if (articleType != null) {
            queryWrapper.eq(Article::getArticleType, articleType);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like(Article::getTitle, keyword);
        }

        queryWrapper.orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getCreateTime);

        return articleMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Page<Article> getArticleList(Integer articleType, Integer pageNum, Integer pageSize) {
        return getArticleList(articleType, null, pageNum, pageSize);
    }

    @Override
    public Article getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article != null) {
            // 浏览量 +1
            Integer views = article.getViews() == null ? 0 : article.getViews();
            article.setViews(views + 1);
            articleMapper.updateById(article);
        }
        return article;
    }

    @Override
    public String addArticle(Article article) {
        // 初始化默认值
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        if (article.getViews() == null) article.setViews(0);
        if (article.getIsTop() == null) article.setIsTop(0);

        int rows = articleMapper.insert(article);
        return rows > 0 ? "发布成功" : "发布失败";
    }

    @Override
    public String updateArticle(Article article) {
        article.setUpdateTime(LocalDateTime.now());
        int rows = articleMapper.updateById(article);
        return rows > 0 ? "修改成功" : "修改失败";
    }

    @Override
    public String deleteArticle(Long id) {
        int rows = articleMapper.deleteById(id);
        return rows > 0 ? "删除成功" : "删除失败";
    }
}
