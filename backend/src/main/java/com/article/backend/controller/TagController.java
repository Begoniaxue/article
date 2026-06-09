package com.article.backend.controller;

import com.article.backend.common.Result;
import com.article.backend.entity.Tag;
import com.article.backend.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    @GetMapping
    public Result<List<Tag>> getAllTags() {
        List<Tag> tags = tagService.getAllTags();
        return Result.success(tags);
    }

    @GetMapping("/article/{articleId}")
    public Result<List<Tag>> getTagsByArticleId(@PathVariable Long articleId) {
        List<Tag> tags = tagService.getTagsByArticleId(articleId);
        return Result.success(tags);
    }

    @PostMapping
    public Result<Void> addTag(@RequestBody Tag tag) {
        boolean result = tagService.save(tag);
        return result ? Result.success() : Result.error("添加标签失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        boolean result = tagService.removeById(id);
        return result ? Result.success() : Result.error("删除标签失败");
    }
}
