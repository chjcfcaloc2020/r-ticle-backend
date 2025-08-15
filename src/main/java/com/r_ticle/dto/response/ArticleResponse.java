package com.r_ticle.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class ArticleResponse {
    private String id;
    private String title;
    private String content;
    private String thumbnail;
    private String authorName;
    private String categoryName;
    private Set<String> tagNames;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
