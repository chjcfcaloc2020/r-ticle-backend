package com.r_ticle.repository;

import com.r_ticle.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, String> {
    List<Article> findByCategoryId(Long categoryId);
}
