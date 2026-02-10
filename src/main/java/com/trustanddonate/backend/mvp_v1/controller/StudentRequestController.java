        package com.trustanddonate.backend.mvp_v1.controller;

        import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
        import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
        import com.trustanddonate.backend.mvp_v1.model.User;
        import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
        import com.trustanddonate.backend.mvp_v1.service.StudentRequestService;
        import com.trustanddonate.backend.mvp_v1.dto.response.RequestTrackingResponse;
        import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;

        import org.springframework.http.ResponseEntity;
        import org.springframework.security.access.prepost.PreAuthorize;
        import org.springframework.web.bind.annotation.*;

        @RestController
        @RequestMapping("/student")
        @PreAuthorize("hasRole('STUDENT')")
        public class StudentRequestController {

        private final StudentRequestService service;
        private final CurrentUserService currentUserService;
        private final RequestTrackingService trackingService;

        public StudentRequestController(
                StudentRequestService service,
                CurrentUserService currentUserService,
                RequestTrackingService trackingService
        ) {
                this.service = service;
                this.currentUserService = currentUserService;
                this.trackingService = trackingService;
        }

        // ✅ CREATE REQUEST
        @PostMapping("/request")
        public ResponseEntity<?> create(@RequestBody CreateRequestDto dto) {
                User student = currentUserService.getCurrentUser();

                return ResponseEntity.ok(
                        StudentRequestMapper.toStudent(
                                service.create(student, dto)
                        )
                );
        }

        // ✅ VIEW MY REQUESTS
        @GetMapping("/requests")
        public ResponseEntity<?> myRequests() {
                User student = currentUserService.getCurrentUser();

                return ResponseEntity.ok(
                        service.getMyRequests(student)
                                .stream()
                                .map(StudentRequestMapper::toStudent)
                                .toList()
                );
        }

        // ✅ VIEW SINGLE REQUEST (OWN ONLY)
        @GetMapping("/request/{id}")
        public ResponseEntity<?> myRequest(@PathVariable Long id) {
                User student = currentUserService.getCurrentUser();

                return ResponseEntity.ok(
                        StudentRequestMapper.toStudent(
                                service.getMyRequestById(id, student)
                        )
                );
        }

       @GetMapping("/request/{id}/tracking")
@PreAuthorize("hasRole('STUDENT')")
public ResponseEntity<?> myRequestTracking(
        @PathVariable Long id
) {
    var student = currentUserService.getCurrentUser();
    var req = service.getMyRequestById(id, student);

    return ResponseEntity.ok(
            trackingService.getTracking(req)
    );
}


}
