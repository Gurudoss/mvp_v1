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

    // STEP 1: Public Request Page
    @GetMapping("/request/{requestIdString}")
    public ResponseEntity<PublicRequestResponse> getPublicRequest(@PathVariable String requestIdString) {
        long id = publicService.parseRequestId(requestIdString);
        return ResponseEntity.ok(publicService.getPublicRequest(id));
    }

    // STEP 3: UPI Donation + Screenshot Upload
    @PostMapping("/request/{requestIdString}/donate")
    public ResponseEntity<?> submitDonation(
            @PathVariable String requestIdString,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("screenshot") MultipartFile screenshot,
            @RequestParam(value = "donorName", required = false) String donorName,
            @RequestParam(value = "donorEmail", required = false) String donorEmail
    ) {
        try {
            long id = publicService.parseRequestId(requestIdString);
            publicService.submitDonation(id, amount, screenshot, donorName, donorEmail);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            // Return the specific error message to the client
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}