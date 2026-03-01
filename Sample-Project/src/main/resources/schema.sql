-- Disable FK checks
SET FOREIGN_KEY_CHECKS = 0;

-- Drop tables safely
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS group_roles;
DROP TABLE IF EXISTS user_groups;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS password;
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS app_groups;
DROP TABLE IF EXISTS modules;
DROP TABLE IF EXISTS users;

-- =========================
-- USERS
-- =========================
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    account_non_expired BIT NOT NULL,
    account_non_locked BIT NOT NULL,
    date_of_birth DATE,
    is_active BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    deleted_at DATETIME(6),
    updated_at DATETIME(6) NOT NULL,
    contact_no VARCHAR(15) NOT NULL,
    user_name VARCHAR(30) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    middle_name VARCHAR(50),
    user_unique_id VARCHAR(50) NOT NULL,
    email_id VARCHAR(100) NOT NULL,
    about VARCHAR(500),
    profile_image VARCHAR(500),
    PRIMARY KEY (id),
    UNIQUE (email_id),
    UNIQUE (user_unique_id),
    UNIQUE (user_name),
    UNIQUE (contact_no)
) ENGINE=InnoDB;

-- =========================
-- MODULES
-- =========================
CREATE TABLE modules (
    module_id BIGINT NOT NULL AUTO_INCREMENT,
    module_type VARCHAR(100) NOT NULL,
    module_name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (module_id),
    UNIQUE (module_name)
) ENGINE=InnoDB;

-- =========================
-- ROLES
-- =========================
CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (name)
) ENGINE=InnoDB;

-- =========================
-- GROUPS
-- =========================
CREATE TABLE app_groups (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    parent_user_id BIGINT,
    PRIMARY KEY (id),
    UNIQUE (name)
) ENGINE=InnoDB;

-- =========================
-- PERMISSIONS
-- =========================
CREATE TABLE permissions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    module_id BIGINT NOT NULL,
    can_create TINYINT(1) NOT NULL DEFAULT 0,
    can_read TINYINT(1) NOT NULL DEFAULT 0,
    can_update TINYINT(1) NOT NULL DEFAULT 0,
    can_delete TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE (name),
    CONSTRAINT fk_permission_module
        FOREIGN KEY (module_id)
        REFERENCES modules (module_id)
) ENGINE=InnoDB;

-- =========================
-- PASSWORD
-- =========================
CREATE TABLE password (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    salt VARCHAR(255),
    failed_attempts INT NOT NULL,
    is_expired BIT NOT NULL,
    must_change BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    password_changed_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (user_id),
    CONSTRAINT fk_password_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
) ENGINE=InnoDB;

-- =========================
-- ADDRESSES
-- =========================
CREATE TABLE addresses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    is_primary BIT NOT NULL,
    latitude FLOAT(53),
    longitude FLOAT(53),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    zipcode BIGINT NOT NULL,
    address_type VARCHAR(20) NOT NULL,
    organisation_name VARCHAR(50),
    city VARCHAR(150) NOT NULL,
    country VARCHAR(150) NOT NULL,
    district VARCHAR(150) NOT NULL,
    landmark VARCHAR(150),
    state VARCHAR(150) NOT NULL,
    taluka VARCHAR(150),
    village VARCHAR(150),
    address_line_1 VARCHAR(255) NOT NULL,
    address_line_2 VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_address_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
) ENGINE=InnoDB;

-- =========================
-- JOIN TABLES
-- =========================
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role
        FOREIGN KEY (role_id)
        REFERENCES roles (id),
    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_id)
        REFERENCES permissions (id)
) ENGINE=InnoDB;

CREATE TABLE group_roles (
    group_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (group_id, role_id),
    CONSTRAINT fk_group_roles_group
        FOREIGN KEY (group_id)
        REFERENCES app_groups (id),
    CONSTRAINT fk_group_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles (id)
) ENGINE=InnoDB;

CREATE TABLE user_groups (
    user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, group_id),
    CONSTRAINT fk_user_groups_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),
    CONSTRAINT fk_user_groups_group
        FOREIGN KEY (group_id)
        REFERENCES app_groups (id)
) ENGINE=InnoDB;

-- Re-enable FK checks
SET FOREIGN_KEY_CHECKS = 1;