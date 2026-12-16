package com.canadan.rbac.dto.login;

import lombok.Getter;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class LoginRequest {
    @NotBlank String username;
    @NotBlank String password;
}
