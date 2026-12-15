-- 1. Ba vai trò
INSERT INTO roles (name, description) VALUES
    ('ADMIN',   'Toàn quyền quản trị hệ thống'),
    ('MANAGER', 'Quản lý người dùng, không được xoá'),
    ('USER',    'Người dùng thông thường, chỉ xem');

-- 2. Các quyền, đặt tên theo dạng <tài-nguyên>:<hành-động>
INSERT INTO permissions (name, description) VALUES
    ('user:read',   'Xem danh sách và chi tiết người dùng'),
    ('user:create', 'Tạo người dùng mới'),
    ('user:update', 'Cập nhật thông tin người dùng'),
    ('user:delete', 'Xoá người dùng'),
    ('role:read',   'Xem danh sách vai trò'),
    ('role:assign', 'Gán vai trò cho người dùng');

-- 3. Nối vai trò với quyền, tra theo tên chứ không đoán id
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM (VALUES
    ('ADMIN',   'user:read'),
    ('ADMIN',   'user:create'),
    ('ADMIN',   'user:update'),
    ('ADMIN',   'user:delete'),
    ('ADMIN',   'role:read'),
    ('ADMIN',   'role:assign'),
    ('MANAGER', 'user:read'),
    ('MANAGER', 'user:create'),
    ('MANAGER', 'user:update'),
    ('USER',    'user:read')
) AS m(role_name, permission_name)
JOIN roles       r ON r.name = m.role_name
JOIN permissions p ON p.name = m.permission_name;