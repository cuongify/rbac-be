package com.canadan.rbac.controller;

import org.springframework.web.bind.annotation.PostMapping;

import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.canadan.rbac.dto.auth.LoginRequest;
import com.canadan.rbac.dto.auth.LoginResponse;
import com.canadan.rbac.service.AuthService;
import com.canadan.rbac.dto.auth.MeResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    // Spring tự truyền Authentication vào tham số, không cần tự đi lấy
    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {
        return new MeResponse(
                // getName() trả về chính chuỗi ta đặt làm principal trong bộ lọc: username
                authentication.getName(),
                // Danh sách quyền, chuyển từ đối tượng GrantedAuthority sang chuỗi
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet()));
    }


}