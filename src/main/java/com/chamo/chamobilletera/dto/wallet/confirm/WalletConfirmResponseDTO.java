package com.chamo.chamobilletera.dto.wallet.confirm;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WalletConfirmResponseDTO {
    private String sessionId;
    private BigDecimal balance;
}
