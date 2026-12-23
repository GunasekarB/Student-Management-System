package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DepartmentRequest(
        @NotBlank(message = "Department name is required") @Size(max = 100) String name,
        @Size(max = 255) String description) {}
