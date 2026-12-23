package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AssignmentRequest(
        @NotNull(message = "Teacher is required") Long teacherId,
        @NotNull(message = "Subject is required") Long subjectId,
        @NotNull(message = "Class is required") Long classId) {}
