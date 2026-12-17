package com.canadan.rbac.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
    String accessToken;
    String tokenType;
    Long expiresIn;
}