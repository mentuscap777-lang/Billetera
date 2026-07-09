package com.chamo.chamobilletera.dto.customer.register;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerRegisterResponseDTO {
    private String document;
    private String fullName;
    private String email;
    private String phone;
}
