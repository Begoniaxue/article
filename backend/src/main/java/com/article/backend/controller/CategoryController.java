package com.article.backend.controller;

import com.article.backend.common.Result;
import com.article.backend.entity.Category;
import com.article.backend.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    @PostMapping
    public Result<Void> addCategory(@RequestBody Category category) {
        boolean result = categoryService.save(category);
        return result ? Result.success() : Result.error("添加分类失败");
    }

    @PutMapping
    public Result<Void> updateCategory(@RequestBody Category category) {
        boolean result = categoryService.updateById(category);
        return result ? Result.success() : Result.error("更新分类失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        boolean result = categoryService.removeById(id);
        return result ? Result.success() : Result.error("删除分类失败");
    }
}
