package com.chamo.chamobilletera.dto.wallet.confirm;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WalletConfirmRequestDTO {

    @NotBlank(message = "sessionId is required")
    private String sessionId;

    @NotBlank(message = "token is required")
    private String token;
}
