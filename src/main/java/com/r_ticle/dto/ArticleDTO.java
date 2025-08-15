package com.r_ticle.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class ArticleDTO {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Content is required")
    private String content;

    @NotBlank(message = "Thumbnail is required")
    private String thumbnail;

    private Long categoryId;
    private Set<Long> tagIds;
}
