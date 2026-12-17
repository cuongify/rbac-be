package com.canadan.rbac.dto.auth;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MeResponse {
    String username;            // tên đăng nhập, lấy từ 'subject' của token
    Set<String> authorities;    // gộp cả role (có tiền tố ROLE_) lẫn permission
}