package com.interviewprep.ecom_project_be.config;

import com.interviewprep.ecom_project_be.models.Permission;
import com.interviewprep.ecom_project_be.models.Role;
import com.interviewprep.ecom_project_be.models.User;
import com.interviewprep.ecom_project_be.repositories.PermissionRepository;
import com.interviewprep.ecom_project_be.repositories.RoleRepository;
import com.interviewprep.ecom_project_be.repositories.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@Slf4j
public class RoleAndPermissionInitializer implements ApplicationRunner {
    
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public RoleAndPermissionInitializer(RoleRepository roleRepository, PermissionRepository permissionRepository, 
                                       UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        initializePermissions();
        initializeRoles();
        initializeDefaultUsers();
    }
    
    private void initializePermissions() {
        String[] permissionNames = {
            "READ_PRODUCTS",
            "WRITE_PRODUCTS",
            "DELETE_PRODUCTS",
            "MANAGE_USERS",
            "VIEW_ORDERS",
            "MANAGE_ORDERS"
        };
        
        for (String permName : permissionNames) {
            if (permissionRepository.findByName(permName).isEmpty()) {
                Permission permission = new Permission();
                permission.setName(permName);
                permission.setDescription("Permission: " + permName);
                permissionRepository.save(permission);
                log.info("✓ Permission created: {}", permName);
            }
        }
    }
    
    private void initializeRoles() {
        // Create USER role
        if (roleRepository.findByName("ROLE_USER").isEmpty()) {
            Role userRole = new Role();
            userRole.setName("ROLE_USER");
            userRole.setDescription("Standard user role");
            
            Set<Permission> userPerms = new HashSet<>();
            userPerms.add(permissionRepository.findByName("READ_PRODUCTS").orElseThrow());
            userPerms.add(permissionRepository.findByName("VIEW_ORDERS").orElseThrow());
            userRole.setPermissions(userPerms);
            
            roleRepository.save(userRole);
            log.info("✓ Role created: ROLE_USER");
        }
        
        // Create ADMIN role
        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            adminRole.setDescription("Administrator role with full access");
            
            Set<Permission> adminPerms = new HashSet<>(permissionRepository.findAll());
            adminRole.setPermissions(adminPerms);
            
            roleRepository.save(adminRole);
            log.info("✓ Role created: ROLE_ADMIN");
        }
    }
    
    private void initializeDefaultUsers() {
        // Create default admin user
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@ecommerce.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setEnabled(true);
            
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            admin.setRoles(new HashSet<>(Set.of(adminRole)));
            
            userRepository.save(admin);
            log.info("✓ Default admin user created: admin");
        }
        
        // Create default test user
        if (!userRepository.existsByUsername("user")) {
            User testUser = new User();
            testUser.setUsername("user");
            testUser.setEmail("user@ecommerce.com");
            testUser.setPassword(passwordEncoder.encode("user123"));
            testUser.setFirstName("Test");
            testUser.setLastName("User");
            testUser.setEnabled(true);
            
            Role userRole = roleRepository.findByName("ROLE_USER").orElseThrow();
            testUser.setRoles(new HashSet<>(Set.of(userRole)));
            
            userRepository.save(testUser);
            log.info("✓ Default test user created: user");
        }
    }
}
