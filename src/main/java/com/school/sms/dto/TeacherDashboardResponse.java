package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record TeacherDashboardResponse(String teacherName, String department, long assignments, long classes,
                                      long subjects, long students, long marksEntered) {}
