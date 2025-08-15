package com.r_ticle.service;

import com.r_ticle.dto.ArticleDTO;
import com.r_ticle.dto.response.ArticleResponse;
import com.r_ticle.entity.Article;
import com.r_ticle.entity.Category;
import com.r_ticle.entity.Tag;
import com.r_ticle.entity.User;
import com.r_ticle.exception.ResourceNotFoundException;
import com.r_ticle.repository.ArticleRepository;
import com.r_ticle.repository.CategoryRepository;
import com.r_ticle.repository.TagRepository;
import com.r_ticle.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    @Transactional
    public ArticleResponse createArticle(ArticleDTO articleDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User author = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Username not found"));
        Article article = new Article();
        article.setTitle(articleDTO.getTitle());
        article.setContent(articleDTO.getContent());
        article.setThumbnail(articleDTO.getThumbnail());
        article.setAuthor(author);
        if (articleDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(articleDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            article.setCategory(category);
        }
        if (articleDTO.getTagIds() != null && !articleDTO.getTagIds().isEmpty()) {
            Set<Tag> tags = new HashSet<>(tagRepository.findAllById(articleDTO.getTagIds()));
            article.setTags(tags);
        }
        return convertToDTO(articleRepository.save(article));
    }

    public List<ArticleResponse> getAllArticles() {
        return articleRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public ArticleResponse getArticleById(String id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        return convertToDTO(article);
    }

    @Transactional
    public ArticleResponse updateArticle(String id, ArticleDTO articleDTO) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        article.setTitle(articleDTO.getTitle());
        article.setContent(articleDTO.getContent());
        article.setThumbnail(articleDTO.getThumbnail());
        // update category
        if (articleDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(articleDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            article.setCategory(category);
        } else {
            article.setCategory(null);
        }
        // update tags
        if (articleDTO.getTagIds() != null) {
            Set<Tag> tags = new HashSet<>(tagRepository.findAllById(articleDTO.getTagIds()));
            article.setTags(tags);
        }
        return convertToDTO(articleRepository.save(article));
    }

    public void deleteArticle(String id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        articleRepository.delete(article);
    }

    private ArticleResponse convertToDTO(Article article) {
        return ArticleResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .thumbnail(article.getThumbnail())
                .authorName(article.getAuthor().getUsername())
                .categoryName(article.getCategory() != null ? article.getCategory().getName() : null)
                .tagNames(article.getTags().stream().map(Tag::getName).collect(Collectors.toSet()))
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }
}
