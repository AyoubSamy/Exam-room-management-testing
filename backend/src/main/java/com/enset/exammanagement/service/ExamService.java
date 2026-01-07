package com.enset.exammanagement.service;

import com.enset.exammanagement.dto.ExamRequest;
import com.enset.exammanagement.dto.ExamResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface ExamService {

    ExamResponse createExam(ExamRequest request);

    ExamResponse updateExam(Long id, ExamRequest request);

    void deleteExam(Long id);

    ExamResponse getExam(Long id);

    List<ExamResponse> getAllExams();

    List<ExamResponse> getExamsBetween(LocalDateTime start, LocalDateTime end);

    ExamResponse assignRoom(Long examId, Long roomId);
}
