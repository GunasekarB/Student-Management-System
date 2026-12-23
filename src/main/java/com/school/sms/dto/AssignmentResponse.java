package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AssignmentResponse(Long id, Long teacherId, String teacherName, Long subjectId, String subjectName,
                                 String subjectCode, Long classId, String className) {}
