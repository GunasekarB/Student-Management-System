package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AcademicYearResponse(Long id, String name, LocalDate startDate, LocalDate endDate, boolean current) {
}
