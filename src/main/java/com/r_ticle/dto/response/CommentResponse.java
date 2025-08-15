package com.r_ticle.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private String content;
    private String authorName;
    private String articleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
