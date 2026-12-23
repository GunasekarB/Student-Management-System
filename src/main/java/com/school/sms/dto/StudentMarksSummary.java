package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record StudentMarksSummary(List<MarkResponse> marks, BigDecimal totalMarksObtained, BigDecimal totalMaxMarks,
                                  BigDecimal averageMarks, BigDecimal averagePercentage) {}
