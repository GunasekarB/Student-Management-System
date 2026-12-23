package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record StudentResponse(Long id, String username, String admissionNumber, String firstName, String lastName,
                              String email, String phone, LocalDate dateOfBirth,
                              Long sectionId, String sectionName, Long classId, String className,
                              Long academicYearId, String academicYearName) {}
