package com.article.backend.service.impl;

import com.article.backend.entity.Article;
import com.article.backend.entity.Tag;
import com.article.backend.mapper.ArticleMapper;
import com.article.backend.mapper.TagMapper;
import com.article.backend.service.ArticleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private TagMapper tagMapper;

    @Override
    public IPage<Article> getArticlePage(Integer pageNum, Integer pageSize, Integer status, String keyword, Long categoryId) {
        Page<Article> page = new Page<>(pageNum, pageSize);
        IPage<Article> result = articleMapper.selectArticlePage(page, status, keyword, categoryId);
        for (Article article : result.getRecords()) {
            List<Tag> tags = tagMapper.selectTagsByArticleId(article.getId());
            article.setTags(tags);
        }
        return result;
    }

    @Override
    public Article getArticleDetail(Long id) {
        Article article = articleMapper.selectArticleDetail(id);
        if (article != null) {
            List<Tag> tags = tagMapper.selectTagsByArticleId(id);
            article.setTags(tags);
        }
        return article;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateArticle(Article article) {
        boolean result;
        if (article.getId() == null) {
            article.setStatus(article.getStatus() == null ? 0 : article.getStatus());
            result = save(article);
        } else {
            Article existing = getById(article.getId());
            if (existing != null && existing.getStatus() == 1 && article.getStatus() == 0) {
                article.setStatus(1);
            }
            result = updateById(article);
        }

        if (result) {
            articleMapper.deleteArticleTag(article.getId());
            if (article.getTagIds() != null && !article.getTagIds().isEmpty()) {
                articleMapper.insertArticleTag(article.getId(), article.getTagIds());
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publishArticle(Long id) {
        Article article = getById(id);
        if (article == null) {
            return false;
        }
        article.setStatus(1);
        article.setPublishedAt(LocalDateTime.now());
        return updateById(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean offlineArticle(Long id) {
        Article article = getById(id);
        if (article == null) {
            return false;
        }
        article.setStatus(2);
        return updateById(article);
    }

    @Override
    public boolean incrementViewCount(Long id) {
        return articleMapper.incrementViewCount(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteArticle(Long id) {
        articleMapper.deleteArticleTag(id);
        return removeById(id);
    }
}
