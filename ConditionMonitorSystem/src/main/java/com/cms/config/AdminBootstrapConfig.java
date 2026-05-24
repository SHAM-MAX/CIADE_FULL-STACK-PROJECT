package com.cms.config;

import com.cms.model.Role;
import com.cms.model.User;
import com.cms.repository.CompanyRepository;
import com.cms.repository.RoleRepository;
import com.cms.repository.UserRepository;
import com.cms.security.SecurityConstants;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfig {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapConfig.class);
    private static final String LOCAL_FALLBACK_PASSWORD = "local-admin-change-me";

    @Bean
    ApplicationRunner adminBootstrapRunner(
            UserRepository userRepository,
            RoleRepository roleRepository,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.bootstrap-enabled:false}") boolean bootstrapEnabled,
            @Value("${app.admin.default-username}") String username,
            @Value("${app.admin.default-password}") String password,
            @Value("${app.admin.default-email}") String email,
            @Value("${app.admin.default-name}") String name
    ) {
        return args -> {
            if (!bootstrapEnabled) {
                return;
            }
            if (LOCAL_FALLBACK_PASSWORD.equals(password)) {
                throw new IllegalStateException("ADMIN_DEFAULT_PASSWORD must be set when admin bootstrap is enabled");
            }
            if (userRepository.existsByUsername(username)) {
                log.info("Admin bootstrap skipped username={} reason=user_exists", username);
                return;
            }

            Role adminRole = roleRepository.findByName(SecurityConstants.ROLE_SUPER_ADMIN)
                    .or(() -> roleRepository.findByName(SecurityConstants.ROLE_ADMIN))
                    .orElseThrow(() -> new IllegalStateException("ADMIN role is missing"));
            var company = companyRepository.findByCode("DEFAULT")
                    .orElseThrow(() -> new IllegalStateException("DEFAULT company is missing"));

            User admin = new User();
            admin.setUsername(username);
            admin.setName(name);
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setCompany(company);
            admin.setRoles(Set.of(adminRole));

            userRepository.save(admin);
            log.warn("Admin bootstrap created default admin username={}", username);
        };
    }
}
