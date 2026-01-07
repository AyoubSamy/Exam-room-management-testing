package com.enset.exammanagement.service.impl;

import com.enset.exammanagement.dto.ExamRequest;
import com.enset.exammanagement.dto.ExamResponse;
import com.enset.exammanagement.exception.BusinessRuleException;
import com.enset.exammanagement.exception.ResourceNotFoundException;
import com.enset.exammanagement.model.Exam;
import com.enset.exammanagement.model.Room;
import com.enset.exammanagement.repository.ExamRepository;
import com.enset.exammanagement.repository.RoomRepository;
import com.enset.exammanagement.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public ExamResponse createExam(ExamRequest request) {
        Exam exam = Exam.builder()
                .moduleName(request.moduleName())
                .startDateTime(request.startDateTime())
                .durationMinutes(request.durationMinutes())
                .studentCount(request.studentCount())
                .build();
        exam.computeEndDateTime();
        if (request.roomId() != null) {
            Room room = getRoom(request.roomId());
            validateRoomAssignment(exam, room, null);
            exam.setRoom(room);
        }
        Exam saved = examRepository.save(exam);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExamResponse updateExam(Long id, ExamRequest request) {
        Exam existing = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        existing.setModuleName(request.moduleName());
        existing.setStartDateTime(request.startDateTime());
        existing.setDurationMinutes(request.durationMinutes());
        existing.setStudentCount(request.studentCount());
        existing.computeEndDateTime();
        if (request.roomId() != null) {
            Room room = getRoom(request.roomId());
            validateRoomAssignment(existing, room, id);
            existing.setRoom(room);
        } else {
            existing.setRoom(null);
        }
        return toResponse(existing);
    }

    @Override
    @Transactional
    public void deleteExam(Long id) {
        Exam existing = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        examRepository.delete(existing);
    }

    @Override
    public ExamResponse getExam(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        return toResponse(exam);
    }

    @Override
    public List<ExamResponse> getAllExams() {
        return examRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ExamResponse> getExamsBetween(LocalDateTime start, LocalDateTime end) {
        return examRepository.findByStartDateTimeBetween(start, end).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExamResponse assignRoom(Long examId, Long roomId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        Room room = getRoom(roomId);
        validateRoomAssignment(exam, room, exam.getId());
        exam.setRoom(room);
        return toResponse(exam);
    }

    private Room getRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
    }

    private void validateRoomAssignment(Exam exam, Room room, Long examIdToExclude) {
        if (room.getCapacity() < exam.getStudentCount()) {
            throw new BusinessRuleException("Room capacity insufficient");
        }
        boolean hasConflict = examRepository.findByRoom(room).stream()
                .filter(existing -> examIdToExclude == null || !existing.getId().equals(examIdToExclude))
                .anyMatch(existing -> overlaps(existing, exam));
        if (hasConflict) {
            throw new BusinessRuleException("Room already booked for this time range");
        }
    }

    private boolean overlaps(Exam existing, Exam candidate) {
        return existing.getStartDateTime().isBefore(candidate.getEndDateTime()) &&
                existing.getEndDateTime().isAfter(candidate.getStartDateTime());
    }

    private ExamResponse toResponse(Exam exam) {
        Long roomId = exam.getRoom() != null ? exam.getRoom().getId() : null;
        String roomName = exam.getRoom() != null ? exam.getRoom().getName() : null;
        return new ExamResponse(
                exam.getId(),
                exam.getModuleName(),
                exam.getStartDateTime(),
                exam.getEndDateTime(),
                exam.getDurationMinutes(),
                exam.getStudentCount(),
                roomId,
                roomName
        );
    }
}
