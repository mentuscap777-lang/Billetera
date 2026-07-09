package com.chamo.chamobilletera.exception;

import com.chamo.chamobilletera.constant.CodeErrorConstant;
import org.springframework.http.HttpStatus;

public class InsufficientBalanceException extends ApiException {

    public InsufficientBalanceException(String message) {
        super(message, HttpStatus.BAD_REQUEST.value(), CodeErrorConstant.INSUFFICIENT_BALANCE);
    }

}
