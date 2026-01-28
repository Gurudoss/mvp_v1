package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentRequestResponse;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.StudentRequestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentRequestController {

    private final StudentRequestService service;
    private final CurrentUserService currentUserService;

    public StudentRequestController(
            StudentRequestService service,
            CurrentUserService currentUserService
    ) {
        this.service = service;
        this.currentUserService = currentUserService;
    }

    // ✅ CREATE REQUEST
    @PostMapping("/request")
    public ResponseEntity<StudentRequestResponse> create(
            @Valid @RequestBody CreateRequestDto dto
    ) {
        User student = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                StudentRequestMapper.toStudent(
                        service.create(student, dto)
                )
        );
    }

    //  VIEW MY REQUESTS (PAGINATED)
    @GetMapping("/requests")
    public ResponseEntity<Page<StudentRequestResponse>> myRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        //  HARD LIMIT (security)
        size = Math.min(size, 50);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        User student = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                service.getMyRequests(student, pageable)
                        .map(StudentRequestMapper::toStudent)
        );
    }

    //  VIEW SINGLE REQUEST (OWN ONLY)
    @GetMapping("/request/{id}")
    public ResponseEntity<StudentRequestResponse> myRequest(
            @PathVariable Long id
    ) {
        User student = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                StudentRequestMapper.toStudent(
                        service.getMyRequestById(id, student)
                )
        );
    }
    // ✏️ EDIT REQUEST (DAY 33 IMMUTABILITY RULE)
@PatchMapping("/request/{id}")
public ResponseEntity<StudentRequestResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody CreateRequestDto dto
) {
    User student = currentUserService.getCurrentUser();

    return ResponseEntity.ok(
            StudentRequestMapper.toStudent(
                    service.update(id, student, dto)
            )
    );
}

}
