package com.rm.identity_service.configuration;

import com.rm.commonlibrary.enums.ErrorCode;
import com.rm.commonlibrary.enums.RoleType;
import com.rm.commonlibrary.enums.UserStatus;
import com.rm.commonlibrary.exception.AppException;
import com.rm.identity_service.entity.Role;
import com.rm.identity_service.entity.User;
import com.rm.identity_service.repository.RoleRepository;
import com.rm.identity_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;


@Configuration
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppInitConfig {
    RoleRepository roleRepository;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    static String ADMIN_USERNAME = "admin";
    static String ADMIN_PASSWORD = "revotech";

    //Init set of roles to the database if it hasn't been done yet
    @Bean
    @ConditionalOnProperty(
            prefix = "spring",
            value = "datasource.driverClassName",
            havingValue = "com.mysql.cj.jdbc.Driver")
    @Order(Ordered.HIGHEST_PRECEDENCE)
    ApplicationRunner createRolesSet() {
        return args -> {
            for (RoleType roleType : RoleType.values()) {
                if (!roleRepository.existsByRoleType(roleType)) {
                    Role role = new Role();
                    role.setRoleType(roleType);
                    roleRepository.save(role);
                }
            }
            log.info("Created set of roles by default!");
        };
    }

    //init a default admin account
    @Bean
    @ConditionalOnProperty(
            prefix = "spring",
            value = "datasource.driverClassName",
            havingValue = "com.mysql.cj.jdbc.Driver")
    ApplicationRunner createAdminAccount() {
        return args -> {
            //check if the default admin exist
            if (userRepository.findByUsername(ADMIN_USERNAME).isEmpty()) {
                User admin = new User();
                Role adminRole = roleRepository.findByRoleType(RoleType.ADMIN)
                        .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
                //set admin account details
                admin.setUsername(ADMIN_USERNAME);
                admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
                admin.setUserStatus(UserStatus.ONLINE);
                admin.setRoles(Set.of(adminRole));

                userRepository.save(admin);
                log.info("Admin account created, change password now!");
            }
        };
    }
}


