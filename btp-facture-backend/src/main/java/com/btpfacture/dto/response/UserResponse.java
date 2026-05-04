package com.btpfacture.dto.response;

import com.btpfacture.entity.enums.UserRole;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private String prenom;
    private String nom;
    private UserRole role;
    private String authProvider;
    private boolean actif;
    private LocalDateTime createdAt;
}
