package com.article.backend.service.impl;

import com.article.backend.entity.Tag;
import com.article.backend.mapper.TagMapper;
import com.article.backend.service.TagService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    public List<Tag> getAllTags() {
        QueryWrapper<Tag> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("id");
        return list(wrapper);
    }

    @Override
    public List<Tag> getTagsByArticleId(Long articleId) {
        return tagMapper.selectTagsByArticleId(articleId);
    }
}
