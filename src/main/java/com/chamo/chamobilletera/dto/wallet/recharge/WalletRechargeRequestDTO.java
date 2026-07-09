package com.chamo.chamobilletera.dto.wallet.recharge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WalletRechargeRequestDTO {

    @NotBlank(message = "Document is required")
    private String document;

    @NotBlank(message = "Phone is required")
    private String phone;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;
}
