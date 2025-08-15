package com.r_ticle.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TagDTO {
    @NotBlank(message = "Tag name is required")
    private String name;

    @NotBlank(message = "Slug is required")
    private String slug;
}
