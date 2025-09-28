-- 建表（推荐使用 users）
DROP TABLE IF EXISTS "users_roles";
-- 建表（推荐使用 users）
DROP TABLE IF EXISTS "users";
-- 建表（推荐使用 users）
DROP TABLE IF EXISTS "roles";


-- 用户表
CREATE TABLE "users" (
                         id BIGSERIAL PRIMARY KEY,
                         username VARCHAR(50) UNIQUE NOT NULL,
                         password VARCHAR(100) NOT NULL,
                         email VARCHAR(255) UNIQUE,
                         phone VARCHAR(20) UNIQUE,
                         enabled BOOLEAN DEFAULT TRUE,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE roles (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(50) UNIQUE NOT NULL,  -- 如：ROLE_ADMIN, ROLE_USER
                       description VARCHAR(200),
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户角色关联表（多对多）
CREATE TABLE users_roles (
                             user_id BIGINT NOT NULL REFERENCES "users"(id) ON DELETE CASCADE,
                             role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
                             PRIMARY KEY (user_id, role_id)
);

-- 示例数据
INSERT INTO "users" (username, password, email, phone) VALUES
                                                           ('admin', '$2a$10$...', 'admin@liimou.com',NULL),
                                                           ('zhangsan', '$2a$10$...', NULL,'18250888888');

INSERT INTO roles (name, description) VALUES
                                          ('ROLE_ADMIN', '管理员'),
                                          ('ROLE_USER', '普通用户'),
                                          ('ROLE_EDITOR', '内容编辑');

INSERT INTO users_roles (user_id, role_id) VALUES
                                               (1, 1), -- admin -> ROLE_ADMIN
                                               (1, 2), -- admin -> ROLE_USER
                                               (2, 2), -- zhangsan -> ROLE_USER
                                               (2, 3); -- zhangsan -> ROLE_EDITOR


-- 重置序列，确保下次插入从正确值开始
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
-- 重置序列，确保下次插入从正确值开始
SELECT setval('roles_id_seq', (SELECT MAX(id) FROM roles));
