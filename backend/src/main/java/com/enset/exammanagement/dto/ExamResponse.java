package com.enset.exammanagement.dto;

import java.time.LocalDateTime;

public record ExamResponse(
        Long id,
        String moduleName,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        int durationMinutes,
        int studentCount,
        Long roomId,
        String roomName
) {
}
