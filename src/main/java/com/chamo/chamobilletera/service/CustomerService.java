package com.chamo.chamobilletera.service;

import com.chamo.chamobilletera.constant.CodeErrorConstant;
import com.chamo.chamobilletera.dto.ApiResponseDTO;
import com.chamo.chamobilletera.dto.customer.register.CustomerRegisterRequestDTO;
import com.chamo.chamobilletera.dto.customer.register.CustomerRegisterResponseDTO;
import com.chamo.chamobilletera.entity.CustomerEntity;
import com.chamo.chamobilletera.entity.WalletEntity;
import com.chamo.chamobilletera.exception.ResourceExistsException;
import com.chamo.chamobilletera.repository.CustomerRepository;
import com.chamo.chamobilletera.repository.WalletRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@AllArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final WalletRepository walletRepository;
    private final MessageService messageService;

    public ApiResponseDTO<CustomerRegisterResponseDTO> register(CustomerRegisterRequestDTO request) {
        log.info("Registering customer with document {}", request.getDocument());

        // the document must be unique
        if (customerRepository.existsByDocument(request.getDocument())) {
            throw new ResourceExistsException(messageService.get("customer.already-exists"));
        }

        CustomerEntity customerEntity = new CustomerEntity();
        customerEntity.setDocument(request.getDocument());
        customerEntity.setFullName(request.getFullName());
        customerEntity.setEmail(request.getEmail());
        customerEntity.setPhone(request.getPhone());
        customerRepository.save(customerEntity);

        // every customer starts with a wallet at 0
        WalletEntity walletEntity = new WalletEntity();
        walletEntity.setCustomer(customerEntity);
        walletEntity.setBalance(BigDecimal.ZERO);
        walletRepository.save(walletEntity);

        CustomerRegisterResponseDTO customerRegisterResponseDTO = new CustomerRegisterResponseDTO();
        customerRegisterResponseDTO.setDocument(customerEntity.getDocument());
        customerRegisterResponseDTO.setFullName(customerEntity.getFullName());
        customerRegisterResponseDTO.setEmail(customerEntity.getEmail());
        customerRegisterResponseDTO.setPhone(customerEntity.getPhone());

        ApiResponseDTO<CustomerRegisterResponseDTO> apiResponseDTO = new ApiResponseDTO<>();
        apiResponseDTO.setSuccess(true);
        apiResponseDTO.setCode(CodeErrorConstant.SUCCESS);
        apiResponseDTO.setMessage(messageService.get("customer.registered"));
        apiResponseDTO.setData(customerRegisterResponseDTO);
        return apiResponseDTO;
    }
}
