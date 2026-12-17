/**
Request có header "Authorization: Bearer <token>"
        │
        ▼
1. Cắt bỏ "Bearer " → token
        │
        ▼
2. jwtService.parseClaims(token) → Claims (payload)
        │
        ├─ Thành công ──► lấy roles, permissions
        │                   │
        │                   ▼
        │          tạo authorities = [ROLE_x, perm_y, ...]
        │                   │
        │                   ▼
        │          UsernamePasswordAuthenticationToken(subject, null, authorities)
        │                   │
        │                   ▼
        │          SecurityContextHolder.setAuthentication(...)
        │
        └─ Thất bại (JwtException) ──► clearContext() + log
        │
        ▼
filterChain.doFilter()  → đi tiếp vào Authorization rules
 */
package com.canadan.rbac.security; // Khai báo package chứa filter bảo mật của ứng dụng

import java.io.IOException;                    // Exception cho I/O (doFilterInternal throws)
import java.util.ArrayList;                    // List có thể thêm phần tử động (dùng cho authorities)
import java.util.List;                         // Interface List

import org.springframework.http.HttpHeaders;  // Chứa hằng số tên header chuẩn (vd AUTHORIZATION)
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// ↑ Đối tượng Authentication dùng để đại diện "người dùng đã xác thực" trong SecurityContext
import org.springframework.security.core.authority.SimpleGrantedAuthority;
// ↑ Đại diện 1 quyền/role, vd "ROLE_ADMIN" hay "user:read"
import org.springframework.security.core.context.SecurityContextHolder;
// ↑ Nơi lưu SecurityContext (thông tin xác thực) cho từng request/thread
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// ↑ Tạo đối tượng Details (IP, sessionId...) gắn vào Authentication
import org.springframework.stereotype.Component; // Đánh dấu class là Spring Bean
import org.springframework.web.filter.OncePerRequestFilter;
// ↑ Base class đảm bảo filter chỉ chạy ĐÚNG 1 LẦN cho mỗi request

import io.jsonwebtoken.Claims;     // Interface đại diện payload (claims) của JWT
import io.jsonwebtoken.JwtException; // Exception chung khi JWT không hợp lệ/hết hạn/chữ ký sai
import jakarta.servlet.FilterChain;   // Chuỗi filter để gọi tiếp filter kế tiếp
import jakarta.servlet.ServletException; // Exception của Servlet
import jakarta.servlet.http.HttpServletRequest;  // Request HTTP
import jakarta.servlet.http.HttpServletResponse; // Response HTTP
import lombok.RequiredArgsConstructor; // Lombok: tự sinh constructor cho các field final

@Component                  // Đăng ký class này là Bean trong Spring container
@RequiredArgsConstructor    // Tự sinh constructor nhận JwtService (nhờ field final)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService; // Service dùng để parse/verify JWT (được inject)

    /**
     * Helper: lấy ra một danh sách String từ claim của JWT một cách an toàn.
     *
     * Vì sao cần helper này?
     *  - claims.get(key) trả về Object (có thể là List, String, Number...)
     *  - Nếu ép kiểu trực tiếp (List<String>) sẽ bị warning unchecked
     *  - Cách này lọc bỏ phần tử không phải String => tránh ClassCastException
     *
     * @param claims payload JWT
     * @param key    tên claim cần lấy (vd "roles", "permissions")
     * @return danh sách String; rỗng nếu claim không tồn tại hoặc không phải List
     */
    private List<String> getStringList(Claims claims, String key) {
        Object val = claims.get(key);               // Lấy giá trị claim theo key (Object)
        if (val instanceof List<?> list) {          // Kiểm tra có phải là List không
            return list.stream()                    // Duyệt từng phần tử
                    .filter(String.class::isInstance) // Chỉ giữ phần tử là String
                    .map(String.class::cast)          // Ép kiểu an toàn sang String
                    .toList();                        // Gom lại thành List<String> (Java 16+)
        }
        return List.of();                           // Không phải List => trả list rỗng
    }

    /**
     * Phương thức chính chạy cho mỗi request.
     * Nhiệm vụ:
     *   1. Đọc header Authorization
     *   2. Nếu có "Bearer <token>" => parse JWT
     *   3. Lấy roles + permissions từ claims
     *   4. Tạo Authentication và đưa vào SecurityContext
     *   5. Cho request đi tiếp trong filter chain
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Lấy giá trị header "Authorization" (vd "Bearer eyJhbGci...")
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Chỉ xử lý nếu header tồn tại và đúng định dạng "Bearer ..."
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); // Cắt bỏ "Bearer " (7 ký tự) để lấy token
            try {
                // Parse + verify chữ ký JWT, trả về phần payload (Claims)
                Claims claims = jwtService.parseClaims(token);

                // Lấy danh sách role từ claim "roles"
                List<String> roles = this.getStringList(claims, "roles");

                // ⚠️ LỖI: đang truyền "token" thay vì "permissions"
                // Sửa thành: this.getStringList(claims, "permissions")
                List<String> permissions = this.getStringList(claims, token);

                // Danh sách quyền (authorities) sẽ gắn vào Authentication
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();

                // Với mỗi role => thêm tiền tố "ROLE_" (quy ước của Spring Security
                // để dùng hasRole(...) / hasAuthority(...) phân biệt role vs permission)
                if (roles != null) {
                    roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));
                }

                // Với mỗi permission => giữ nguyên tên (dùng cho hasAuthority(...))
                if (permissions != null) {
                    permissions.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
                }

                // Tạo đối tượng Authentication:
                //   principal   = claims.getSubject()  (thường là username/userId)
                //   credentials = null                 (không cần mật khẩu, đã xác thực bằng JWT)
                //   authorities = danh sách quyền vừa tạo
                var authentication = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, authorities);

                // Gắn thêm thông tin request (IP, sessionId...) vào Authentication
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                // Đưa Authentication vào SecurityContext của thread hiện tại
                // => các bước phân quyền phía sau sẽ thấy người dùng đã xác thực
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (JwtException | IllegalArgumentException ex) {
                // Token hết hạn, chữ ký sai, format lỗi... => coi như chưa xác thực
                SecurityContextHolder.clearContext(); // Xóa context để chắc chắn không có auth cũ
                logger.debug("JWT không hợp lệ: " + ex.getMessage()); // Log ở mức debug
            }
        }

        // Cho request đi tiếp tới filter kế tiếp / controller
        // (dù có xác thực thành công hay không, request vẫn phải đi tiếp)
        filterChain.doFilter(request, response);
    }
}