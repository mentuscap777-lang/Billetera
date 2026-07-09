package com.chamo.chamobilletera.exception;

import com.chamo.chamobilletera.constant.CodeErrorConstant;
import org.springframework.http.HttpStatus;

public class ResourceExistsException extends ApiException {

    public ResourceExistsException(String message) {
        super(message, HttpStatus.CONFLICT.value(), CodeErrorConstant.VALIDATION);
    }

}
