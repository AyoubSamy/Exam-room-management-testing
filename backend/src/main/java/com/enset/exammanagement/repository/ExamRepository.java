package com.enset.exammanagement.repository;

import com.enset.exammanagement.model.Exam;
import com.enset.exammanagement.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByRoom(Room room);

    List<Exam> findByStartDateTimeBetween(LocalDateTime start, LocalDateTime end);
}
