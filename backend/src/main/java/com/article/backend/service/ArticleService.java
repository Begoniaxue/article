package com.article.backend.service;

import com.article.backend.entity.Article;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ArticleService extends IService<Article> {
    IPage<Article> getArticlePage(Integer pageNum, Integer pageSize, Integer status, String keyword, Long categoryId);

    Article getArticleDetail(Long id);

    boolean saveOrUpdateArticle(Article article);

    boolean publishArticle(Long id);

    boolean offlineArticle(Long id);

    boolean incrementViewCount(Long id);

    boolean deleteArticle(Long id);
}
