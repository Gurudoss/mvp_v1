package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.dto.response.AdminDonationResponse;
import com.trustanddonate.backend.mvp_v1.model.Donation;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;

public class DonationMapper {

    public static AdminDonationResponse toAdminDonationResponse(Donation d, String baseUrl) {

        AdminDonationResponse dto = new AdminDonationResponse();

        dto.setId(d.getId());
        dto.setAmount(d.getAmount());
        dto.setTransactionId(d.getTransactionId());
        dto.setDonatedAt(
    d.getDonatedAt() != null
        ? d.getDonatedAt().toString()
        : null
);

        if (d.getPaymentScreenshotPath() != null) {
            dto.setProofUrl(baseUrl + "/files/secure/" + d.getPaymentScreenshotPath());
        }

        
        if (d.getDonor() != null) {
    dto.setDonorName(d.getDonor().getName());
    dto.setDonorEmail(d.getDonor().getEmail());
} else {
    dto.setDonorName(d.getAnonymousDonorName());
    dto.setDonorEmail(d.getAnonymousDonorEmail());
}



StudentRequest req = d.getRequest();

if (req != null) {

    dto.setPaymentType(req.getPaymentType());

    if ("UPI".equals(req.getPaymentType())) {
        dto.setUpiId(req.getUpiId());

    } else if ("BANK".equals(req.getPaymentType())) {
        dto.setAccountName(req.getAccountName());
        dto.setAccountNumber(req.getAccountNumber());
        dto.setBankName(req.getBankName());
        dto.setIfsc(req.getIfsc());

    } else if ("LINK".equals(req.getPaymentType())) {
        dto.setPaymentLink(req.getPaymentLink());
    }
}

return dto;
    }
}