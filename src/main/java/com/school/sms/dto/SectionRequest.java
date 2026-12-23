package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SectionRequest(
        @NotBlank(message = "Section name is required") @Size(max = 20) String name,
        @NotNull(message = "Class is required") Long classId) {}
