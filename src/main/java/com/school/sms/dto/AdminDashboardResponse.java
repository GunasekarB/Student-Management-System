package com.school.sms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AdminDashboardResponse(long students, long teachers, long departments, long classes, long sections,
                                    long subjects, long assignments, long marksRecords) {}
