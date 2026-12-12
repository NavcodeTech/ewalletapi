package org.wallet.service.entity;

public enum BatchStatus {
    UPLOADED,
    VALIDATING,
    VALIDATED,
    VALIDATION_FAILED,
    PROCESSING,
    COMPLETED,
    PARTIALLY_COMPLETED,
    FAILED
}
