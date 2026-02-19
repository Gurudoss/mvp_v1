package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentRequestRepository extends JpaRepository<StudentRequest, Long> {

    @Query("SELECT r FROM StudentRequest r LEFT JOIN FETCH r.documents WHERE r.student = :student")
    List<StudentRequest> findByStudentWithDocuments(User student);

    @Query("SELECT r FROM StudentRequest r LEFT JOIN FETCH r.documents WHERE r.id = :id AND r.student = :student")
    Optional<StudentRequest> findByIdAndStudentWithDocuments(Long id, User student);

    Optional<StudentRequest> findByIdAndStudent(Long id, User student);

    List<StudentRequest> findByStatus(RequestStatus status);

    Optional<StudentRequest> findByIdAndStatus(Long id, RequestStatus status);

    List<StudentRequest> findAllByStatusAndDeadlineBefore(RequestStatus status, LocalDate deadline);
}