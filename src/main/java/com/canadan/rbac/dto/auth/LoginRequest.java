package com.canadan.rbac.dto.auth;

import lombok.Getter;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class LoginRequest {
    @NotBlank String username;
    @NotBlank String password;
}
