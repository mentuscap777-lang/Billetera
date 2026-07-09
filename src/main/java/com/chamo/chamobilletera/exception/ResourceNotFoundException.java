package com.chamo.chamobilletera.exception;

import com.chamo.chamobilletera.constant.CodeErrorConstant;
import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND.value(), CodeErrorConstant.CUSTOMER_NOT_FOUND);
    }

}
