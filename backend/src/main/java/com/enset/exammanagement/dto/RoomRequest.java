package com.enset.exammanagement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoomRequest(
        @NotBlank(message = "Room name is required")
        @Size(max = 100, message = "Room name must be at most 100 characters")
        String name,
        @Min(value = 1, message = "Capacity must be at least 1")
        int capacity
) {
}
