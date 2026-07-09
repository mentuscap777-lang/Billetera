package com.chamo.chamobilletera.exception;

import com.chamo.chamobilletera.constant.CodeErrorConstant;
import org.springframework.http.HttpStatus;

public class InvalidTokenException extends ApiException {

    public InvalidTokenException(String message) {
        super(message, HttpStatus.BAD_REQUEST.value(), CodeErrorConstant.INVALID_TOKEN);
    }

}
