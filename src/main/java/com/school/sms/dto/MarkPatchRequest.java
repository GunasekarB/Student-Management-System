package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record MarkPatchRequest(
        @DecimalMin(value = "0.0", message = "Marks obtained cannot be negative") @Digits(integer = 4, fraction = 2) BigDecimal marksObtained,
        @DecimalMin(value = "0.01", message = "Maximum marks must be greater than 0") @Digits(integer = 4, fraction = 2) BigDecimal maxMarks,
        @Size(max = 255, message = "Remarks can be at most 255 characters") String remarks) {}
