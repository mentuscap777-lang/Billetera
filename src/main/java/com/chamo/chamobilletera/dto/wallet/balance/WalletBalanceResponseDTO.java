package com.chamo.chamobilletera.dto.wallet.balance;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WalletBalanceResponseDTO {
    private BigDecimal balance;
    private String fullName;
}
