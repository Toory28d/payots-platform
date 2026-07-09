package com.payouts.payman.entity;

import java.util.List;
import java.util.Map;

public enum PaymentStatus {
    pending,
    processing,
    paid,
    failed;

    private static final Map<PaymentStatus, List<PaymentStatus>> ALLOWED_TRANSITIONS = Map.of(
            pending, List.of(processing, failed),
            processing, List.of(paid, failed),
            paid, List.of(),
            failed, List.of(pending) // allow retry
    );

    public boolean canTransitionTo(PaymentStatus next) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, List.of()).contains(next);
    }

    public List<PaymentStatus> allowedTransitions() {
        return ALLOWED_TRANSITIONS.getOrDefault(this, List.of());
    }
}
