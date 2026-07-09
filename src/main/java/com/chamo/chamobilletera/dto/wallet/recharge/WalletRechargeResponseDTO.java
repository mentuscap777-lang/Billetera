package com.chamo.chamobilletera.dto.wallet.recharge;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class WalletRechargeResponseDTO {
    private String document;
    private BigDecimal balance;
}
