package com.chamo.chamobilletera.controller;

import com.chamo.chamobilletera.dto.ApiResponseDTO;
import com.chamo.chamobilletera.dto.customer.register.CustomerRegisterRequestDTO;
import com.chamo.chamobilletera.dto.customer.register.CustomerRegisterResponseDTO;
import com.chamo.chamobilletera.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<CustomerRegisterResponseDTO>> register(@Valid @RequestBody CustomerRegisterRequestDTO request) {
        ApiResponseDTO<CustomerRegisterResponseDTO> apiResponseDTO = customerService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponseDTO);
    }
}
