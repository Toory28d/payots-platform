package kz.payouts.contracts.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum ContractStatus {
    DRAFT("draft"),
    SENT("sent"),
    SIGNED("signed"),
    ACTIVE("active"),
    CLOSED("closed"),
    CANCELLED("cancelled");

    private final String value;

    ContractStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    private static final Map<ContractStatus, Set<ContractStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(ContractStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(DRAFT, EnumSet.of(SENT, CANCELLED));
        ALLOWED_TRANSITIONS.put(SENT, EnumSet.of(SIGNED, CANCELLED));
        ALLOWED_TRANSITIONS.put(SIGNED, EnumSet.of(ACTIVE, CANCELLED));
        ALLOWED_TRANSITIONS.put(ACTIVE, EnumSet.of(CLOSED, CANCELLED));
        ALLOWED_TRANSITIONS.put(CLOSED, EnumSet.noneOf(ContractStatus.class));
        ALLOWED_TRANSITIONS.put(CANCELLED, EnumSet.noneOf(ContractStatus.class));
    }

    public Set<ContractStatus> allowedNext() {
        return ALLOWED_TRANSITIONS.get(this);
    }

    public boolean canTransitionTo(ContractStatus next) {
        return ALLOWED_TRANSITIONS.get(this).contains(next);
    }

    @JsonCreator
    public static ContractStatus fromValue(String value) {
        for (ContractStatus status : values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status: " + value);
    }
}
