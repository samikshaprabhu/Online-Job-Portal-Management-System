package com.jobnest.service;

import com.jobnest.controller.Dtos.LoginRequest;
import com.jobnest.controller.Dtos.RegisterRequest;
import com.jobnest.entity.*;
import com.jobnest.exception.ApiException;
import com.jobnest.repository.*;
import com.jobnest.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final CompanyRepository companies;
    private final RecruiterRepository recruiters;
    private final JobSeekerRepository seekers;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;
    private final NotificationService notifications;

    public AuthService(UserRepository users, RoleRepository roles, CompanyRepository companies,
                       RecruiterRepository recruiters, JobSeekerRepository seekers,
                       PasswordEncoder encoder, JwtUtil jwt, NotificationService notifications) {
        this.users = users; this.roles = roles; this.companies = companies; this.recruiters = recruiters;
        this.seekers = seekers; this.encoder = encoder; this.jwt = jwt; this.notifications = notifications;
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest req) {
        String role = req.role().trim().toUpperCase();
        if (!role.equals("JOB_SEEKER") && !role.equals("RECRUITER"))
            throw ApiException.badRequest("Role must be JOB_SEEKER or RECRUITER");
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw ApiException.conflict("An account with this email already exists");
        if (role.equals("RECRUITER") && (req.companyName() == null || req.companyName().isBlank()))
            throw ApiException.badRequest("Company name is required for recruiters");

        User u = new User();
        u.setName(req.name().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(req.password()));
        u.setPhone(req.phone());
        u.setRole(roles.findByName(role).orElseThrow(() -> ApiException.badRequest("Role not configured")));
        u.setStatus(role.equals("RECRUITER") ? UserStatus.PENDING : UserStatus.ACTIVE);
        u = users.save(u);

        if (role.equals("JOB_SEEKER")) {
            JobSeeker js = new JobSeeker();
            js.setUser(u);
            seekers.save(js);
            notifications.notify(u, "Welcome to JOBNEST! Complete your profile and upload your resume to start applying.");
            return Mapper.m("message", "Registration successful. You can login now.");
        }
        Company c = new Company();
        c.setName(req.companyName().trim());
        c = companies.save(c);
        Recruiter r = new Recruiter();
        r.setUser(u);
        r.setCompany(c);
        recruiters.save(r);
        notifications.notifyAdmins("New recruiter registration awaiting approval: " + u.getName() + " (" + c.getName() + ")");
        return Mapper.m("message", "Registration successful. Your recruiter account will be activated after admin approval.");
    }

    public Map<String, Object> login(LoginRequest req) {
        User u = users.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        if (!encoder.matches(req.password(), u.getPassword()))
            throw ApiException.unauthorized("Invalid email or password");
        if (u.getStatus() == UserStatus.PENDING)
            throw ApiException.forbidden("Your recruiter account is awaiting admin approval.");
        if (u.getStatus() == UserStatus.BLOCKED)
            throw ApiException.forbidden("Your account has been blocked. Contact the administrator.");
        return Mapper.m("token", jwt.generate(u.getEmail(), u.getRole().getName()), "user", Mapper.user(u));
    }
}
