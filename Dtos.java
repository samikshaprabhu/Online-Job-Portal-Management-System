package com.jobnest.controller;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(
            @NotBlank(message = "Name is required") @Size(max = 100) String name,
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Password is required") @Size(min = 6, max = 60, message = "Password must be 6-60 characters") String password,
            @Pattern(regexp = "^$|^[0-9+\\- ]{7,15}$", message = "Enter a valid phone number") String phone,
            @NotBlank(message = "Role is required") String role,
            String companyName) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password) {}

    public record JobRequest(
            @NotBlank(message = "Title is required") @Size(max = 150) String title,
            @NotBlank(message = "Description is required") @Size(max = 5000) String description,
            @NotBlank(message = "Location is required") String location,
            @NotBlank(message = "Job type is required") String jobType,
            String experienceLevel, String category,
            @PositiveOrZero(message = "Minimum salary cannot be negative") Integer salaryMin,
            @PositiveOrZero(message = "Maximum salary cannot be negative") Integer salaryMax,
            String skills,
            @Min(value = 1, message = "Openings must be at least 1") Integer openings,
            LocalDate deadline,
            String status) {}

    public record CompanyRequest(
            @NotBlank(message = "Company name is required") String name,
            String website, String industry, String location, String companySize,
            @Size(max = 2000) String description, String designation) {}

    public record SeekerProfileRequest(
            @NotBlank(message = "Name is required") String name,
            @Pattern(regexp = "^$|^[0-9+\\- ]{7,15}$", message = "Enter a valid phone number") String phone,
            String headline, String location, String skills, String education,
            @PositiveOrZero Integer experienceYears, @Size(max = 2000) String about) {}

    public record StatusRequest(@NotBlank(message = "Status is required") String status) {}

    public record ReportRequest(@NotBlank(message = "Reason is required") @Size(max = 500) String reason) {}
}
