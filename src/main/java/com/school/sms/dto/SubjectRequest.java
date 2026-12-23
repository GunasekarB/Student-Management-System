package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SubjectRequest(
        @NotBlank(message = "Subject name is required") @Size(max = 100) String name,
        @NotBlank(message = "Subject code is required") @Size(max = 20) String code,
        @NotNull(message = "Department is required") Long departmentId) {}
