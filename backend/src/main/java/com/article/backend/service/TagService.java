package com.article.backend.service;

import com.article.backend.entity.Tag;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface TagService extends IService<Tag> {
    List<Tag> getAllTags();

    List<Tag> getTagsByArticleId(Long articleId);
}
