package org.wallet.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateBeneficiaryRequest(

        @NotNull
        @Positive
        Long beneficiaryUserId,

        @NotBlank
        @Size(min = 2, max = 50)
        String nickname

) {}
