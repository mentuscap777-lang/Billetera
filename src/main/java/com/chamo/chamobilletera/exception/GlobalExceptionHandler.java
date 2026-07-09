package com.chamo.chamobilletera.exception;

import com.chamo.chamobilletera.constant.CodeErrorConstant;
import com.chamo.chamobilletera.dto.ApiResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handles all our business exceptions
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleApiException(ApiException exception) {

        ApiResponseDTO<Object> response = new ApiResponseDTO<>();
        response.setSuccess(false);
        response.setCode(exception.getCode());
        response.setMessage(exception.getMessage());
        response.setData(null);

        return ResponseEntity
                .status(exception.getStatus())
                .body(response);
    }

    // Handles the @Valid validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleValidation(MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList()
                .toString();

        ApiResponseDTO<Object> response = new ApiResponseDTO<>();
        response.setSuccess(false);
        response.setCode(CodeErrorConstant.VALIDATION);
        response.setMessage(message);
        response.setData(null);

        return ResponseEntity
                .status(400)
                .body(response);
    }

    // Any other error we don't control ends up here
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<?>> handleException(Exception exception) {

        ApiResponseDTO<Object> response = new ApiResponseDTO<>();
        response.setSuccess(false);
        response.setCode(CodeErrorConstant.INTERNAL_ERROR);
        response.setMessage(exception.getMessage());
        response.setData(null);

        return ResponseEntity
                .status(500)
                .body(response);
    }
}
