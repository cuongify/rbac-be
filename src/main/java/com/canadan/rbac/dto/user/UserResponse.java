package com.canadan.rbac.dto.user;

import java.time.OffsetDateTime;
import java.util.Set;
import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class UserResponse {
    Long id;
    String username;
    String email;
    boolean enabled;
    OffsetDateTime createdAt;
    Set<String> roles;
}