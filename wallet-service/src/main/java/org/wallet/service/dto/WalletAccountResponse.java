package org.wallet.service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletAccountResponse(
        Long userId,
        String username,
        Long walletId,
        BigDecimal balance,
        String status,
        LocalDateTime createdAt
) {
}
