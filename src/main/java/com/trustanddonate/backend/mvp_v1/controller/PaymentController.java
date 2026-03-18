package com.trustanddonate.backend.mvp_v1.controller;

// import com.razorpay.Order;
// import com.razorpay.RazorpayClient;
// import com.razorpay.Utils;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.DonorService;
// import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final StudentRequestRepository requestRepo;
    private final DonorService donorService;
    private final CurrentUserService currentUserService;

    // @Value("${razorpay.key.id}")
    // private String keyId;

    // @Value("${razorpay.key.secret}")
    // private String keySecret;

    public PaymentController(StudentRequestRepository requestRepo, DonorService donorService, CurrentUserService currentUserService) {
        this.requestRepo = requestRepo;
        this.donorService = donorService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> data) throws Exception {
        // TODO: Uncomment and implement when Razorpay keys are available.
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(Map.of("message", "Online payment gateway is not configured yet."));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> data) throws Exception {
        // TODO: Uncomment and implement when Razorpay keys are available.
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(Map.of("message", "Online payment gateway is not configured yet."));
    }
}