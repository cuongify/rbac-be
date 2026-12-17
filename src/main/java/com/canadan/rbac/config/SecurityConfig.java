package com.canadan.rbac.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.canadan.rbac.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;

// Cho phép dùng @PreAuthorize, @PostAuthorize trên các phương thức
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration // Thông class config
@EnableMethodSecurity   // ← THÊM DÒNG NÀY. Thiếu nó, mọi @PreAuthorize bị bỏ qua trong im lặng
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // =====================================================================
            // 1. TẮT CSRF
            // =====================================================================
            // Mặc định Spring Security bật CSRF cho request thay đổi dữ liệu
            // (POST/PUT/DELETE...) — yêu cầu CSRF token.
            //
            // TẮT vì:
            //   - Dùng JWT (stateless), không dùng session/cookie để xác thực
            //   - JWT gửi qua header "Authorization: Bearer ..." (không phải cookie)
            //     => trình duyệt KHÔNG tự gửi kèm => không thể bị "mượn" phiên
            //   => nguy cơ CSRF bị loại bỏ, không cần CSRF token
            //
            // LƯU Ý: Chỉ tắt khi JWT gửi qua header. Nếu dùng cookie thì PHẢI bật.
            .csrf(csrf -> csrf.disable())

            // =====================================================================
            // 2. CHẾ ĐỘ STATELESS (không lưu session)
            // =====================================================================
            // SessionCreationPolicy.STATELESS:
            //   - Không tạo, không dùng HttpSession
            //   - Không lưu SecurityContext giữa các request
            //   - Mỗi request tự xác thực lại qua JWT filter
            //
            // Phù hợp REST API + JWT:
            //   - Server không giữ trạng thái => dễ scale ngang
            //   - Không có cookie JSESSIONID => giảm rủi ro CSRF/session hijacking
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // =====================================================================
            // 3. PHÂN QUYỀN THEO URL (ai được vào đâu)
            // =====================================================================
            // requestMatchers(...).permitAll():
            //   - Endpoint công khai, KHÔNG cần xác thực:
            //       + /api/auth/login  : đăng nhập
            //       + /actuator/health : health check (monitoring/load balancer)
            //       + /error           : trang xử lý lỗi mặc định của Spring Boot
            //
            // anyRequest().authenticated():
            //   - Mọi request còn lại BẮT BUỘC xác thực
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/auth/login", "/actuator/health", "/error")
                    .permitAll()
                    .anyRequest().authenticated())

            // =====================================================================
            // 4. XỬ LÝ LỖI XÁC THỰC (trả gì khi chưa xác thực)
            // =====================================================================
            // HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED):
            //   - Request chưa xác thực đụng endpoint được bảo vệ => trả 401
            //   - Thay hành vi mặc định (redirect 302 về trang login)
            //     vốn không phù hợp với REST API
            .exceptionHandling(e -> e.authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

            // =====================================================================
            // 5. THÊM JWT FILTER VÀO CHUỖI FILTER (xác thực bằng gì)
            // =====================================================================
            // addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class):
            //   - Chèn JWT filter vào TRƯỚC UsernamePasswordAuthenticationFilter
            //   - JWT filter chạy sớm để đọc header Authorization, verify token,
            //     set Authentication vào SecurityContext
            //     TRƯỚC khi Spring Security kiểm tra phân quyền ở bước sau
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}