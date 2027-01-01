package org.wallet.service.dto;

import java.math.BigDecimal;

import org.wallet.service.entity.TransactionType;

public record TransactionHistoryResponse(
        Long id,
        Long senderId,
        Long receiverId,
        BigDecimal amount,
        String referenceId,
        TransactionType type,
        String status,
        String createdAt
) {}
