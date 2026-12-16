package com.canadan.rbac.dto.user;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateUserRequest {
    @NotBlank
    @Email
    @Size(max = 50)
    String email;
    
    Boolean enabled;
    
    Set<String> roles;
}