//package com.sample.service.impl;
//
//import com.sample.model.entity.Group;
//import com.sample.model.entity.Permission;
//import com.sample.model.entity.Role;
//import com.sample.repository.GroupRepository;
//import com.sample.repository.ModuleRepository;
//import com.sample.repository.PermissionRepository;
//import com.sample.repository.RoleRepository;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import com.sample.model.entity.Module ;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.*;
//@Service
//@RequiredArgsConstructor
//@Transactional
//@Slf4j
//public class RBACBootstrapService {
//
//    private final ModuleRepository moduleRepository;
//    private final PermissionRepository permissionRepository;
//    private final RoleRepository roleRepository;
//    private final GroupRepository groupRepository;
//
//    public void initializeRBAC() {
//
//        // 1️⃣ Create Modules
//        Module userModule = createModule("CORE", "USER", "User management");
//        Module roleModule = createModule("CORE", "ROLE", "Role management");
//        Module groupModule = createModule("CORE", "GROUP", "Group management");
//
//        // 2️⃣ Create Permissions
//        Permission userFullPermission =
//                createPermission("USER_FULL_ACCESS", userModule, true, true, true, true);
//
//        Permission roleFullPermission =
//                createPermission("ROLE_FULL_ACCESS", roleModule, true, true, true, true);
//
//        Permission groupFullPermission =
//                createPermission("GROUP_FULL_ACCESS", groupModule, true, true, true, true);
//
//        Permission userReadOnlyPermission =
//                createPermission("USER_READ_ONLY", userModule, false, true, false, false);
//
//        // 3️⃣ Create Roles
//        Role superAdmin = createRole("SUPERADMIN",
//                Set.of(userFullPermission, roleFullPermission, groupFullPermission));
//
//        Role admin = createRole("ADMIN",
//                Set.of(userFullPermission, roleFullPermission, groupFullPermission));
//
//        Role user = createRole("USER",
//                Set.of(userReadOnlyPermission));
//
//        Role guest = createRole("GUEST",
//                Set.of(userReadOnlyPermission));
//
//        // 4️⃣ Create Groups
//        createGroup("CEO", Set.of(superAdmin));
//        createGroup("CTO", Set.of(admin));
//        createGroup("Manager", Set.of(admin, user));
//        createGroup("Employee", Set.of(user, guest));
//
//        log.info("RBAC Initialized Successfully ✅");
//    }
//
//    // --------------------------------------------------------
//
//    private Module createModule(String moduleType, String moduleName, String description) {
//
//        return moduleRepository.findByModuleName(moduleName)
//                .orElseGet(() -> {
//                    Module module = new Module();
//                    module.setModuleType(moduleType);
//                    module.setModuleName(moduleName);
//                    module.setDescription(description);
//                    module.setActive(true);
//                    module.setDeleted(false);
//                    return moduleRepository.save(module);
//                });
//    }
//
//    // --------------------------------------------------------
//
//    private Permission createPermission(String name,
//                                        Module module,
//                                        boolean create,
//                                        boolean read,
//                                        boolean update,
//                                        boolean delete) {
//
//        return permissionRepository.findByName(name)
//                .orElseGet(() -> {
//                    Permission permission = new Permission();
//                    permission.setName(name);
//                    permission.setModule(module);
//                    permission.setCanCreate(create);
//                    permission.setCanRead(read);
//                    permission.setCanUpdate(update);
//                    permission.setCanDelete(delete);
//                    return permissionRepository.save(permission);
//                });
//    }
//
//    // --------------------------------------------------------
//
//    private Role createRole(String roleName, Set<Permission> permissions) {
//
//        return roleRepository.findByName(roleName)
//                .orElseGet(() -> {
//                    Role role = new Role();
//                    role.setName(roleName);
//                    role.setPermissions(permissions);
//                    return roleRepository.save(role);
//                });
//    }
//
//    // --------------------------------------------------------
//
//    private void createGroup(String groupName, Set<Role> roles) {
//
//        if (!groupRepository.existsByName(groupName)) {
//            Group group = new Group();
//            group.setName(groupName);
//            group.setRoles(roles);
//            groupRepository.save(group);
//        }
//    }
//}