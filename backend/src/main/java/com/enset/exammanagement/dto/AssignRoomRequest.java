package com.enset.exammanagement.dto;

import jakarta.validation.constraints.NotNull;

public record AssignRoomRequest(
        @NotNull(message = "Room id is required")
        Long roomId
) {
}
