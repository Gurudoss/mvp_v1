package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.response.PublicRequestResponse;
import com.trustanddonate.backend.mvp_v1.service.PublicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/public")
public class PublicController {

    private final PublicService publicService;

    public PublicController(PublicService publicService) {
        this.publicService = publicService;
    }

    // ✅ PUBLIC REQUEST PAGE — no auth required
    // Frontend: apiFetch(`/public/request/${id}`)
    @GetMapping("/request/{id}")
    public ResponseEntity<PublicRequestResponse> getPublicRequest(@PathVariable Long id) {
        return ResponseEntity.ok(publicService.getPublicRequest(id));
    }

    // ✅ ANONYMOUS DONATION — no auth required
    @PostMapping(value = "/request/{id}/donate", consumes = "multipart/form-data")
    public ResponseEntity<?> submitDonation(
            @PathVariable Long id,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("screenshot") MultipartFile screenshot,
            @RequestParam(value = "donorName", required = false) String donorName,
            @RequestParam(value = "donorEmail", required = false) String donorEmail
    ) throws Exception {
        publicService.submitDonation(id, amount, screenshot, donorName, donorEmail);
        return ResponseEntity.ok().build();
    }
}