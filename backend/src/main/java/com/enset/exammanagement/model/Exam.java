package com.enset.exammanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "exams")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    @NotBlank(message = "Module name is required")
    @Size(max = 150, message = "Module name must be at most 150 characters")
    private String moduleName;

    @Column(nullable = false)
    @NotNull(message = "Start date and time are required")
    @Future(message = "Exam start date must be in the future")
    private LocalDateTime startDateTime;

    @Column(nullable = false)
    private LocalDateTime endDateTime;

    @Column(nullable = false)
    @Min(value = 30, message = "Exam duration must be at least 30 minutes")
    private int durationMinutes;

    @Column(nullable = false)
    @Min(value = 1, message = "Student count must be at least 1")
    private int studentCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @PrePersist
    @PreUpdate
    public void computeEndDateTime() {
        if (startDateTime != null && durationMinutes > 0) {
            this.endDateTime = startDateTime.plusMinutes(durationMinutes);
        }
    }
}
