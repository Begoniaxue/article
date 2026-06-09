package com.article.backend.controller;

import com.article.backend.common.Result;
import com.article.backend.entity.Article;
import com.article.backend.service.ArticleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @GetMapping
    public Result<IPage<Article>> getArticleList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        IPage<Article> page = articleService.getArticlePage(pageNum, pageSize, status, keyword, categoryId);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Article> getArticleDetail(@PathVariable Long id) {
        Article article = articleService.getArticleDetail(id);
        return Result.success(article);
    }

    @PostMapping
    public Result<Void> saveDraft(@RequestBody Article article) {
        article.setStatus(0);
        boolean result = articleService.saveOrUpdateArticle(article);
        return result ? Result.success() : Result.error("保存草稿失败");
    }

    @PutMapping
    public Result<Void> updateArticle(@RequestBody Article article) {
        boolean result = articleService.saveOrUpdateArticle(article);
        return result ? Result.success() : Result.error("更新文章失败");
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publishArticle(@PathVariable Long id) {
        boolean result = articleService.publishArticle(id);
        return result ? Result.success() : Result.error("发布文章失败");
    }

    @PostMapping("/{id}/offline")
    public Result<Void> offlineArticle(@PathVariable Long id) {
        boolean result = articleService.offlineArticle(id);
        return result ? Result.success() : Result.error("下架文章失败");
    }

    @PostMapping("/{id}/view")
    public Result<Void> incrementViewCount(@PathVariable Long id) {
        boolean result = articleService.incrementViewCount(id);
        return result ? Result.success() : Result.error("更新浏览量失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        boolean result = articleService.deleteArticle(id);
        return result ? Result.success() : Result.error("删除文章失败");
    }
}
