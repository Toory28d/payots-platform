package com.payouts.tasks.entity;

import java.util.List;
import java.util.Map;

public enum TaskStatus {
    open,
    in_progress,
    done,
    cancelled;

    private static final Map<TaskStatus, List<TaskStatus>> ALLOWED_TRANSITIONS = Map.of(
            open, List.of(in_progress, cancelled),
            in_progress, List.of(done, cancelled),
            done, List.of(),
            cancelled, List.of()
    );

    public boolean canTransitionTo(TaskStatus next) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, List.of()).contains(next);
    }
}
