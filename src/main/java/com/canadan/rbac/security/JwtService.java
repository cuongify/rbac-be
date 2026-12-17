package com.canadan.rbac.security; // Package chứa các thành phần bảo mật (JWT, filter...)

import java.nio.charset.StandardCharsets; // Chuẩn mã hóa ký tự (UTF-8) để chuyển secret → byte[]
import java.time.Instant;                 // Mốc thời gian UTC (dùng tạo iat, exp)
import java.util.Date;                    // Kiểu ngày giờ của Java cũ (jjwt yêu cầu)
import java.util.Set;                     // Tập hợp không trùng lặp (roles/permissions)

import javax.crypto.SecretKey;            // Khóa bí mật dùng ký/verify JWT (HMAC)

import org.springframework.beans.factory.annotation.Value; // Đọc giá trị từ file cấu hình
import org.springframework.stereotype.Service;             // Đánh dấu Bean tầng business logic

import io.jsonwebtoken.Claims;            // Payload (claims) của JWT sau khi verify
import io.jsonwebtoken.Jwts;             // Entry point chính của thư viện jjwt
import io.jsonwebtoken.security.Keys;    // Helper tạo SecretKey từ chuỗi secret

@Service // Đăng ký class là Bean tầng nghiệp vụ (bản chất giống @Component)
public class JwtService {

    // Khóa bí mật dùng để ký và verify chữ ký JWT (HMAC-SHA)
    // final: không đổi sau khi khởi tạo
    private final SecretKey key;

    // Thời gian sống của token tính bằng mili giây (vd 900000 = 15 phút)
    private final long expirationMs;

    /**
     * Constructor được Spring gọi khi khởi tạo Bean.
     *
     * @Value("${app.jwt.secret}")     : đọc giá trị từ application.yml/properties
     * @Value("${app.jwt.expiration-ms}"): đọc thời gian hết hạn
     *
     * => Constructor injection: Spring tự truyền giá trị cấu hình vào.
     */
    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {

        // Chuyển chuỗi secret (UTF-8) thành SecretKey phù hợp thuật toán HMAC.
        // Keys.hmacShaKeyFor(...) tự chọn thuật toán theo độ dài key:
        //   - 256 bit (32 byte) → HS256
        //   - 384 bit (48 byte) → HS384
        //   - 512 bit (64 byte) → HS512
        // ⚠️ Nếu secret quá ngắn (<32 byte) sẽ ném WeakKeyException.
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        // Lưu thời gian hết hạn để dùng khi tạo token và trả ra ngoài
        this.expirationMs = expirationMs;
    }

    /**
     * Tạo JWT mới từ thông tin người dùng.
     *
     * Cấu trúc token gồm 3 phần: header.payload.signature
     *   - header   : thuật toán ký (tự suy ra từ key)
     *   - payload  : các claim (subject, roles, permissions, iat, exp)
     *   - signature: ký bằng SecretKey => chống sửa nội dung
     *
     * @param username    tên đăng nhập → đặt vào claim "sub" (subject)
     * @param roles       tập role  (vd {"ADMIN","USER"})
     * @param permissions tập quyền (vd {"user:read","user:write"})
     * @return chuỗi JWT đã ký (compact)
     */
    public String generateToken(String username, Set<String> roles, Set<String> permissions) {
        Instant now = Instant.now(); // Thời điểm hiện tại (UTC)

        return Jwts.builder()
                // "sub" (subject): định danh người dùng (thường là username)
                .subject(username)

                // Claim tùy chỉnh: lưu danh sách role vào payload
                .claim("roles", roles)

                // Claim tùy chỉnh: lưu danh sách permission vào payload
                .claim("permissions", permissions)

                // "iat" (issued at): thời điểm phát hành token
                .issuedAt(Date.from(now))

                // "exp" (expiration): thời điểm hết hạn = now + expirationMs
                .expiration(Date.from(now.plusMillis(expirationMs)))

                // Ký token bằng SecretKey (HMAC). Thuật toán tự chọn theo độ dài key
                .signWith(key)

                // Đóng gói thành chuỗi compact "xxx.yyy.zzz"
                .compact();
    }

    /**
     * Trả về thời gian sống của token (ms).
     * Thường dùng để set "expiresIn" trong response login cho client biết.
     */
    public long getExpirationMs() {
        return expirationMs;
    }

    /**
     * Parse + verify chữ ký JWT, trả về payload (Claims).
     *
     * Nếu token:
     *   - sai chữ ký        → SignatureException
     *   - hết hạn           → ExpiredJwtException
     *   - sai định dạng     → MalformedJwtException
     *   - không đúng thuật toán → UnsupportedJwtException
     * Tất cả đều là con của JwtException (bắt ở JwtAuthenticationFilter).
     *
     * @param token chuỗi JWT cần kiểm tra
     * @return Claims = phần payload đã được xác thực chữ ký
     */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                // Cung cấp key để verify chữ ký (bắt buộc trong jjwt 0.12+)
                .verifyWith(key)

                // Tạo đối tượng parser hoàn chỉnh
                .build()

                // Parse token đã ký + verify chữ ký + kiểm tra hạn
                .parseSignedClaims(token)

                // Lấy phần payload (Claims) ra để đọc subject, roles, permissions...
                .getPayload();
    }
}