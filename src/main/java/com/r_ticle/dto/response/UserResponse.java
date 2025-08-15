package com.r_ticle.dto.response;

import com.r_ticle.entity.Role;
import com.r_ticle.entity.Status;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private String id;
    private String username;
    private String email;
    private Role role;
    private boolean isVerified;
    private Status status;
}
