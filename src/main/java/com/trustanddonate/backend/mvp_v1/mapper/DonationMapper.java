package com.trustanddonate.backend.mvp_v1.mapper;

import com.trustanddonate.backend.mvp_v1.dto.response.AdminDonationResponse;
import com.trustanddonate.backend.mvp_v1.model.Donation;

public class DonationMapper {

    public static AdminDonationResponse toAdminDonationResponse(Donation d, String baseUrl) {

        AdminDonationResponse dto = new AdminDonationResponse();

        // 🔴 Donation data
        dto.setId(d.getId());
        dto.setAmount(d.getAmount());
        dto.setTransactionId(d.getTransactionId());

        if (d.getPaymentScreenshotPath() != null) {
            dto.setProofUrl(baseUrl + "/files/" + d.getPaymentScreenshotPath());
        }

        // 🟢 Request + Student data
        if (d.getRequest() != null) {

            dto.setRequestId(d.getRequest().getId());

            if (d.getRequest().getStudent() != null) {
                dto.setStudentName(d.getRequest().getStudent().getName());
            }

            dto.setCollegeName(d.getRequest().getCollegeName());
            dto.setTotalFees(d.getRequest().getTotalFees());
            dto.setFundedAmount(d.getRequest().getFundedAmount());
        }

        // 🟡 Donor info
        if (d.getDonor() != null) {
            dto.setDonorName(d.getDonor().getName());
            dto.setDonorEmail(d.getDonor().getEmail());
        } else {
            dto.setDonorName(d.getAnonymousDonorName());
            dto.setDonorEmail(d.getAnonymousDonorEmail());
        }

        return dto;
    }
}