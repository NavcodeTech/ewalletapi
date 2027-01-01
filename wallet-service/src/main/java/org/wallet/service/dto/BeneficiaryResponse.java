package org.wallet.service.dto;

import java.time.LocalDateTime;

public record BeneficiaryResponse(
        Long id,
        Long beneficiaryUserId,
        String nickname,
        LocalDateTime createdAt
) {}
