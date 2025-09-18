package com.example.wallet.dto;

import com.example.wallet.model.WalletOperation;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class WalletRequest {
    @NotNull
    private UUID walletId;

    @NotNull
    private WalletOperation operationType;

    @NotNull
    @DecimalMin(value = "0.01", inclusive = true)
    private BigDecimal amount;
}
