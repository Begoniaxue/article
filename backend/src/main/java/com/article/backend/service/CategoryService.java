package com.article.backend.service;

import com.article.backend.entity.Category;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> getAllCategories();
}
