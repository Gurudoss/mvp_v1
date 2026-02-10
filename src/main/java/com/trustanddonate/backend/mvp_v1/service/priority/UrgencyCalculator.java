package com.trustanddonate.backend.mvp_v1.service.priority;

import com.trustanddonate.backend.mvp_v1.model.UrgencyLevel;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class UrgencyCalculator {

    public static UrgencyLevel calculate(LocalDate deadline) {

        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), deadline);

        if (daysLeft <= 7) {
            return UrgencyLevel.HIGH;
        }

        if (daysLeft <= 21) {
            return UrgencyLevel.MEDIUM;
        }

        return UrgencyLevel.LOW;
    }
}
