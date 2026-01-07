package com.enset.exammanagement.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ExamRequest(
        @NotBlank(message = "Module name is required")
        @Size(max = 150, message = "Module name must be at most 150 characters")
        String moduleName,
        @NotNull(message = "Start date and time are required")
        @Future(message = "Exam start date must be in the future")
        LocalDateTime startDateTime,
        @Min(value = 30, message = "Exam duration must be at least 30 minutes")
        int durationMinutes,
        @Min(value = 1, message = "Student count must be at least 1")
        int studentCount,
        Long roomId
) {
}
