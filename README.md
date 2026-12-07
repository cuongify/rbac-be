# rbac-be

Backend REST API cho hệ thống quản lý người dùng có phân quyền **RBAC** (Role-Based Access Control): đăng nhập bằng JWT, CRUD user, và kiểm tra quyền theo role ở tầng API.

> Dự án học thực chiến Fullstack & DevOps. Frontend nằm ở repo [rbac-fe](https://github.com/cuongify/rbac-fe).

## Tech stack

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Framework | Spring Boot (Web, Security, Data JPA, Validation) |
| Build | Gradle (dùng Gradle Wrapper `./gradlew`) |
| Database | PostgreSQL, migration bằng Flyway |
| Xác thực | JWT (stateless) |
| Đóng gói | Docker, Docker Compose |
| CI/CD | GitHub Actions |

## Yêu cầu môi trường

- JDK 21
- PostgreSQL 16+ (hoặc chạy bằng Docker)
- Không cần cài Gradle: dùng `./gradlew` có sẵn trong repo

## Chạy local

```bash
# 1. Tạo file cấu hình từ file mẫu, rồi điền giá trị
cp .env.example .env

# 2. Chạy ứng dụng
./gradlew bootRun

# 3. Chạy test
./gradlew test

# 4. Build file jar (nằm trong build/libs/)
./gradlew bootJar
```

API mặc định chạy ở `http://localhost:8080`.

## Biến môi trường

| Biến | Ý nghĩa | Ví dụ |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Profile đang chạy | `dev` |
| `DB_URL` | JDBC URL tới PostgreSQL | `jdbc:postgresql://localhost:5432/rbac` |
| `DB_USERNAME` | User database | `rbac` |
| `DB_PASSWORD` | Mật khẩu database | *(không commit)* |
| `JWT_SECRET` | Khoá ký JWT, tối thiểu 32 byte | *(không commit)* |
| `JWT_EXPIRATION_MS` | Thời hạn token (ms) | `3600000` |
| `CORS_ALLOWED_ORIGINS` | Origin của frontend | `http://localhost:5173` |

## Cấu trúc thư mục

TODO: bổ sung ở bước 1.2 (scaffold backend).

## Quy ước branch & commit

TODO: bổ sung ở bước 1.1c.

## Repo liên quan

- Frontend: [rbac-fe](https://github.com/cuongify/rbac-fe)
