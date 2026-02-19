package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.dto.response.AdminDonationResponse;
import com.trustanddonate.backend.mvp_v1.model.Donation;

public class DonationMapper {

    public static AdminDonationResponse toAdminDonationResponse(Donation donation, String baseUrl) {
        AdminDonationResponse dto = new AdminDonationResponse();
        dto.setId(donation.getId());
        dto.setAmount(donation.getAmount());
        dto.setAnonymousDonorName(donation.getAnonymousDonorName());
        dto.setAnonymousDonorEmail(donation.getAnonymousDonorEmail());
        if (donation.getPaymentScreenshotPath() != null) {
            dto.setPaymentScreenshotUrl(baseUrl + "/files/" + donation.getPaymentScreenshotPath());
        }
        dto.setRequestId(donation.getRequest().getId());
        dto.setStudentName(donation.getRequest().getStudent().getName());
        return dto;
    }
}