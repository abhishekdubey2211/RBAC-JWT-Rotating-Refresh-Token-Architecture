-- =====================================
-- INSERT MODULES
-- =====================================
INSERT INTO modules (module_id, module_type, module_name, description, is_active, is_deleted) VALUES
(1, 'CORE', 'USER',        'User management',        1, 0),
(2, 'CORE', 'ROLE',        'Role management',        1, 0),
(3, 'CORE', 'GROUP',       'Group management',       1, 0),
(4, 'BUSINESS', 'PROJECT', 'Project management',     1, 0),
(5, 'BUSINESS', 'FINANCE', 'Finance management',     1, 0),
(6, 'BUSINESS', 'HR',      'HR management',          1, 0);

-- =====================================
-- INSERT PERMISSIONS
-- =====================================
INSERT INTO permissions (id, name, module_id, can_create, can_read, can_update, can_delete) VALUES
-- CORE FULL
(1,  'USER_FULL_ACCESS',      1, 1, 1, 1, 1),
(2,  'ROLE_FULL_ACCESS',      2, 1, 1, 1, 1),
(3,  'GROUP_FULL_ACCESS',     3, 1, 1, 1, 1),

-- CORE LIMITED
(4,  'USER_READ_ONLY',        1, 0, 1, 0, 0),

-- PROJECT
(5,  'PROJECT_FULL_ACCESS',   4, 1, 1, 1, 1),
(6,  'PROJECT_READ_ONLY',     4, 0, 1, 0, 0),

-- FINANCE
(7,  'FINANCE_FULL_ACCESS',   5, 1, 1, 1, 1),
(8,  'FINANCE_READ_ONLY',     5, 0, 1, 0, 0),

-- HR
(9,  'HR_FULL_ACCESS',        6, 1, 1, 1, 1),
(10, 'HR_READ_ONLY',          6, 0, 1, 0, 0);

-- =====================================
-- INSERT ROLES
-- =====================================
INSERT INTO roles (id, name) VALUES
(1,  'SUPERADMIN'),
(2,  'ADMIN'),
(3,  'USER'),
(4,  'GUEST'),
(5,  'HR_ADMIN'),
(6,  'FINANCE_ADMIN'),
(7,  'PROJECT_MANAGER'),
(8,  'SUPPORT'),
(9,  'AUDITOR');


-- =====================================
-- MAP ROLE → PERMISSIONS
-- =====================================
INSERT INTO role_permissions (role_id, permission_id) VALUES

-- SUPERADMIN (ALL PERMISSIONS)
(1,1),(1,2),(1,3),(1,5),(1,7),(1,9),

-- ADMIN (CORE + PROJECT)
(2,1),(2,2),(2,3),(2,5),

-- USER
(3,4),(3,6),

-- GUEST
(4,4),

-- HR ADMIN
(5,9),(5,10),

-- FINANCE ADMIN
(6,7),(6,8),

-- PROJECT MANAGER
(7,5),(7,6),

-- SUPPORT
(8,4),(8,6),

-- AUDITOR (READ ONLY ALL)
(9,4),(9,6),(9,8),(9,10);


-- =====================================
-- INSERT GROUPS
-- =====================================
INSERT INTO app_groups (id, name, description, parent_user_id) VALUES
(1,  'CEO',         'Executive Leadership', NULL),
(2,  'CTO',         'Technology Head', NULL),
(3,  'Manager',     'Business Managers', NULL),
(4,  'Employee',    'General Employees', NULL),
(5,  'HR',          'HR Department', NULL),
(6,  'Finance',     'Finance Department', NULL),
(7,  'IT',          'IT Department', NULL),
(8,  'Support',     'Customer Support', NULL),
(9,  'Interns',     'Intern Group', NULL);

-- =====================================
-- MAP GROUP → ROLES
-- =====================================
INSERT INTO group_roles (group_id, role_id) VALUES

-- CEO
(1,1),

-- CTO
(2,2),(2,7),

-- Manager
(3,2),(3,7),

-- Employee
(4,3),(4,4),

-- HR
(5,5),

-- Finance
(6,6),

-- IT
(7,7),

-- Support
(8,8),

-- Interns
(9,4);

