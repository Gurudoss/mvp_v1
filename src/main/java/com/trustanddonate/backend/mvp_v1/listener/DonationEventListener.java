package com.trustanddonate.backend.mvp_v1.listener;

import com.trustanddonate.backend.mvp_v1.event.DonationCompletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class DonationEventListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDonationCompleted(DonationCompletedEvent event) {

        // FOR NOW: just log
        System.out.println(
            "Donation completed: " + event
        );

        // Future:
        // - audit log
        // - notification
        // - email
        // - analytics
    }
}
