package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record StudentRequest(
        @Size(min = 3, max = 50, message = "Username must be 3-50 characters") String username,
        @Size(min = 6, max = 100, message = "Password must be at least 6 characters") String password,
        @NotBlank(message = "Admission number is required") @Size(max = 30) String admissionNumber,
        @NotBlank(message = "First name is required") @Size(max = 50) String firstName,
        @NotBlank(message = "Last name is required") @Size(max = 50) String lastName,
        @Email(message = "Email is not valid") @Size(max = 100) String email,
        @Size(max = 20) String phone,
        @Past(message = "Date of birth must be in the past") LocalDate dateOfBirth,
        @NotNull(message = "Section is required") Long sectionId,
        @NotNull(message = "Academic year is required") Long academicYearId) {}
