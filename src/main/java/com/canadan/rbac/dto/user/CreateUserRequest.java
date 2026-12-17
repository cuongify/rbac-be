package com.canadan.rbac.dto.user;

import  java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;


@Getter
public class CreateUserRequest {
    @NotBlank(message = "username không được để trống")
    @Size(min=3, max=50)
    String username;

    @NotBlank(message = "email khong duoc de trong")
    @Email(message = "email có template email")
    @Size(min=10, max = 50)
    String email;

    @NotBlank
    @Size(min = 8, max = 72, message = "mật khẩu từ 8 đến 72 ký tự")
    String password;

    Set<String> roles;
}
