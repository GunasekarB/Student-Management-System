package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record StudentDashboardResponse(String fullName, String admissionNumber, String className, String sectionName,
                                      String academicYear, long subjects, long marksRecorded,
                                      BigDecimal totalMarks, BigDecimal averageMarks) {}
