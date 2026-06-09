package com.article.backend.mapper;

import com.article.backend.entity.Article;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    IPage<Article> selectArticlePage(Page<Article> page, @Param("status") Integer status, @Param("keyword") String keyword, @Param("categoryId") Long categoryId);

    Article selectArticleDetail(@Param("id") Long id);

    void insertArticleTag(@Param("articleId") Long articleId, @Param("tagIds") List<Long> tagIds);

    void deleteArticleTag(@Param("articleId") Long articleId);

    @Update("UPDATE article SET view_count = view_count + 1 WHERE id = #{id} AND status = 1")
    int incrementViewCount(@Param("id") Long id);
}
