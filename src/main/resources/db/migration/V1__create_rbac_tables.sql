create table users (
    id              BIGSERIAL PRIMARY KEY, 
    username        VARCHAR(50) NOT NULL UNIQUE, 
    email           VARCHAR(50) NOT NULL UNIQUE,
    password_hash   VARCHAR(200) NOT NULL, 
    enabled         BOOLEAN NOT NULL DEFAULT TRUE, 
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

create table roles (
    id              BIGSERIAL PRIMARY KEY, 
    name            VARCHAR(50) NOT NULL UNIQUE,
    description     VARCHAR(200) NOT NULL, 
    enabled         BOOLEAN NOT NULL DEFAULT TRUE, 
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

create table permissions (
    id              BIGSERIAL PRIMARY KEY, 
    name            VARCHAR(50) NOT NULL UNIQUE,
    description     VARCHAR(200) NOT NULL, 
    enabled         BOOLEAN NOT NULL DEFAULT TRUE, 
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

create table user_roles (
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id         BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    assigned_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY     (user_id, role_id)
);

create table role_permissions (
    role_id         BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id   BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY     (role_id, permission_id)
);

create table user_permissions (
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    permission_id   BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY     (user_id, permission_id)
);

CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);
CREATE INDEX idx_role_permissions_permission_id ON role_permissions(permission_id);