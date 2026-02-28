package com.pawsome.rescue.auth;

import com.pawsome.rescue.auth.entity.Credentials;
import com.pawsome.rescue.auth.entity.Role;
import com.pawsome.rescue.auth.entity.User;
import com.pawsome.rescue.auth.entity.UserRole;
import com.pawsome.rescue.auth.repository.CredentialsRepository;
import com.pawsome.rescue.auth.repository.RoleRepository;
import com.pawsome.rescue.auth.repository.UserRepository;
import com.pawsome.rescue.auth.repository.UserRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * DataInitializer initializes default data when the application starts for the first time.
 * It creates:
 * 1. Default roles if they don't exist
 * 2. A default admin user if no users exist
 */
@Component
@SuppressWarnings("all")
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CredentialsRepository credentialsRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("🚀 Initializing application data...");

        // Step 1: Initialize roles
        initializeRoles();

        // Step 2: Initialize default admin user if no users exist
        initializeDefaultAdminUser();

        logger.info("✅ Application data initialization completed!");
    }

    /**
     * Creates default roles if they don't already exist
     */
    private void initializeRoles() {
        logger.info("📋 Initializing roles...");

        List<Role.RoleName> defaultRoles = Arrays.asList(
                Role.RoleName.MEMBER,
                Role.RoleName.RESCUE_CAPTAIN,
                Role.RoleName.INVENTORY_MANAGER,
                Role.RoleName.ADMIN,
                Role.RoleName.SUPER_ADMIN
        );

        for (Role.RoleName roleName : defaultRoles) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                roleRepository.save(role);
                logger.info("✅ Role created: {}", roleName);
            } else {
                logger.info("ℹ️  Role already exists: {}", roleName);
            }
        }
    }

    /**
     * Creates a default admin user if no users exist in the system
     */
    private void initializeDefaultAdminUser() {
        logger.info("👤 Checking if default admin user needs to be created...");

        // Check if any users exist
        if (userRepository.count() > 0) {
            logger.info("ℹ️  Users already exist. Skipping default admin user creation.");
            return;
        }

        logger.info("📝 Creating default admin user...");

        try {
            // Create default user
            User adminUser = new User();
            adminUser.setFirstName("Admin");
            adminUser.setLastName("User");
            adminUser.setPhoneNumber("9999999999");
            adminUser.setAddress("Admin Office");
            adminUser.setMotivation("System Administrator");
            adminUser.setHasVehicle(false);
            adminUser.setCanProvideShelter(false);
            adminUser.setHasMedicineBox(false);
            adminUser.setLatitude(0.0);
            adminUser.setLongitude(0.0);
            adminUser.setPosition(User.Position.FOUNDER);
            adminUser.setAvailabilityStatus(User.AvailabilityStatus.Available);
            adminUser.setExperienceLevel(User.ExperienceLevel.Expert);
            adminUser.setJoinedSince(LocalDateTime.now());

            User savedUser = userRepository.save(adminUser);
            logger.info("✅ Default admin user created with ID: {}", savedUser.getId());

            // Create credentials for the admin user
            Credentials credentials = new Credentials();
            credentials.setUser(savedUser);
            credentials.setUsername("admin");
            credentials.setPasswordHash(passwordEncoder.encode("admin123")); // Default password
            credentialsRepository.save(credentials);
            logger.info("✅ Credentials created for admin user");
            logger.warn("⚠️  Default admin credentials - Username: admin, Password: admin123");
            logger.warn("⚠️  PLEASE CHANGE THE DEFAULT PASSWORD IMMEDIATELY!");

            // Assign SUPER_ADMIN and ADMIN roles
            Role superAdminRole = roleRepository.findByName(Role.RoleName.SUPER_ADMIN)
                    .orElseThrow(() -> new RuntimeException("SUPER_ADMIN role not found"));
            Role adminRole = roleRepository.findByName(Role.RoleName.ADMIN)
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

            // Add SUPER_ADMIN role
            UserRole superAdminUserRole = new UserRole();
            superAdminUserRole.setUser(savedUser);
            superAdminUserRole.setRole(superAdminRole);
            userRoleRepository.save(superAdminUserRole);
            logger.info("✅ SUPER_ADMIN role assigned");

            // Add ADMIN role
            UserRole adminUserRole = new UserRole();
            adminUserRole.setUser(savedUser);
            adminUserRole.setRole(adminRole);
            userRoleRepository.save(adminUserRole);
            logger.info("✅ ADMIN role assigned");

            logger.info("✅ Default admin user initialization completed successfully!");

        } catch (Exception e) {
            logger.error("❌ Error creating default admin user", e);
            throw new RuntimeException("Failed to initialize default admin user", e);
        }
    }
}


