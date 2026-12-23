package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ClassRequest(
        @NotBlank(message = "Class name is required") @Size(max = 50) String name,
        @Size(max = 255) String description) {}
