package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Article;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "资讯管理", description = "资讯发布、查询、修改、删除等接口")
@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 获取资讯列表（支持分页、类型筛选、关键词搜索）
     */
    @Operation(summary = "获取资讯列表", description = "分页查询资讯列表，支持类型筛选和关键词搜索")
    @GetMapping("/list")
    public Result<Page<Article>> getList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer articleType,
            @RequestParam(required = false) String keyword
    ) {
        return Result.success(articleService.getArticleList(articleType, keyword, pageNum, pageSize));
    }

    /**
     * 获取资讯详情
     */
    @Operation(summary = "获取资讯详情", description = "根据ID获取资讯详细信息")
    @GetMapping("/{id}")
    public Result<Article> getById(@PathVariable Long id) {
        Article article = articleService.getArticleById(id);
        if (article == null) {
            return Result.error("资讯不存在");
        }
        return Result.success(article);
    }

    /**
     * 发布资讯
     */
    @Operation(summary = "发布资讯", description = "发布新的资讯文章")
    @PostMapping("/add")
    public Result<String> add(@RequestBody Article article) {
        return Result.success(articleService.addArticle(article));
    }

    /**
     * 修改资讯
     */
    @Operation(summary = "修改资讯", description = "修改资讯文章内容")
    @PutMapping("/update")
    public Result<String> update(@RequestBody Article article) {
        return Result.success(articleService.updateArticle(article));
    }

    /**
     * 删除资讯
     */
    @Operation(summary = "删除资讯", description = "删除指定的资讯文章")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return Result.success(articleService.deleteArticle(id));
    }
}
