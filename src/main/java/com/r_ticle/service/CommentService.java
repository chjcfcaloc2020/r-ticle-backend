package com.r_ticle.service;

import com.r_ticle.dto.CommentDTO;
import com.r_ticle.dto.response.CommentResponse;
import com.r_ticle.entity.Article;
import com.r_ticle.entity.Comment;
import com.r_ticle.entity.User;
import com.r_ticle.exception.ResourceNotFoundException;
import com.r_ticle.repository.ArticleRepository;
import com.r_ticle.repository.CommentRepository;
import com.r_ticle.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;

    @Transactional
    public CommentResponse createComment(CommentDTO commentDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Article article = articleRepository.findById(commentDTO.getArticleId())
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        Comment comment = new Comment();
        comment.setContent(commentDTO.getContent());
        comment.setUser(user);
        comment.setArticle(article);
        return convertToDTO(commentRepository.save(comment));
    }

    public List<CommentResponse> getCommentsByArticle(String articleId) {
        return commentRepository.findByArticleId(articleId).stream().map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CommentResponse getCommentById(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        return convertToDTO(comment);
    }

    @Transactional
    public CommentResponse updateComment(Long id, CommentDTO commentDTO) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        checkCommentOwnership(comment);
        comment.setContent(commentDTO.getContent());
        return convertToDTO(commentRepository.save(comment));
    }

    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        checkCommentOwnershipOrAdmin(comment);
        commentRepository.delete(comment);
    }

    private CommentResponse convertToDTO(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorName(comment.getUser().getUsername())
                .articleId(comment.getArticle().getId())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    private void checkCommentOwnership(Comment comment) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        if (!comment.getUser().getUsername().equals(currentUsername)) {
            throw new RuntimeException("You are not the owner of this comment");
        }
    }

    private void checkCommentOwnershipOrAdmin(Comment comment) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ADMIN"));

        if (!comment.getUser().getUsername().equals(currentUsername) && !isAdmin) {
            throw new RuntimeException("Unauthorized to delete this comment");
        }
    }
}
