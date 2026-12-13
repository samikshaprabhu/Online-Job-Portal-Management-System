package com.jobnest.config;

import com.jobnest.entity.Role;
import com.jobnest.entity.User;
import com.jobnest.entity.UserStatus;
import com.jobnest.repository.RoleRepository;
import com.jobnest.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Makes sure the 3 roles and a default admin account always exist. */
@Component
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public DataInitializer(RoleRepository roles, UserRepository users, PasswordEncoder encoder) {
        this.roles = roles; this.users = users; this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        for (String r : new String[]{"ADMIN", "RECRUITER", "JOB_SEEKER"}) {
            if (roles.findByName(r).isEmpty()) roles.save(new Role(r));
        }
        if (!users.existsByEmail("admin@jobnest.com")) {
            User admin = new User();
            admin.setName("JOBNEST Admin");
            admin.setEmail("admin@jobnest.com");
            admin.setPassword(encoder.encode("Admin@123"));
            admin.setRole(roles.findByName("ADMIN").orElseThrow());
            admin.setStatus(UserStatus.ACTIVE);
            users.save(admin);
            System.out.println(">>> Default admin created: admin@jobnest.com / Admin@123");
        }
    }
}
