package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record TeacherResponse(Long id, String username, String employeeNumber, String firstName, String lastName,
                              String email, String phone, Long departmentId, String departmentName) {}
