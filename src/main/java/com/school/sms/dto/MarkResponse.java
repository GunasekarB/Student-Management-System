package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record MarkResponse(Long id, Long studentId, String studentName, String admissionNumber,
                           Long assignmentId, String teacherName, String subjectName, String subjectCode,
                           String className, String sectionName,
                           BigDecimal marksObtained, BigDecimal maxMarks, BigDecimal percentage,
                           String remarks, LocalDateTime updatedDate) {}
