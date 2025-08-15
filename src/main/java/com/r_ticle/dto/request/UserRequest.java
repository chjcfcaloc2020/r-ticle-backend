package com.r_ticle.dto.request;

import com.r_ticle.entity.Role;
import com.r_ticle.entity.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRequest {
    @NotEmpty(message = "Username not empty")
    @NotBlank(message = "Username is required")
    @Size(min = 6, max = 16, message = "Username must be from 6 to 16 characters")
    private String username;

    @NotEmpty(message = "Email not empty")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotEmpty(message = "Password not empty")
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be from 6 characters or more")
    private String password;

    private Role role;
    private boolean isVerified;
    private Status status;
}
