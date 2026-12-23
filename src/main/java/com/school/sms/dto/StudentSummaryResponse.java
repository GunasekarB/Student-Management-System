package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record StudentSummaryResponse(Long id, String admissionNumber, String fullName, String className, String sectionName) {}
