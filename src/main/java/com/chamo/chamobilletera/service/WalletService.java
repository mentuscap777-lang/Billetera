package com.chamo.chamobilletera.service;

import com.chamo.chamobilletera.constant.CodeErrorConstant;
import com.chamo.chamobilletera.dto.ApiResponseDTO;
import com.chamo.chamobilletera.dto.wallet.balance.WalletBalanceResponseDTO;
import com.chamo.chamobilletera.dto.wallet.confirm.WalletConfirmRequestDTO;
import com.chamo.chamobilletera.dto.wallet.confirm.WalletConfirmResponseDTO;
import com.chamo.chamobilletera.dto.wallet.pay.WalletPayRequestDTO;
import com.chamo.chamobilletera.dto.wallet.pay.WalletPayResponseDTO;
import com.chamo.chamobilletera.dto.wallet.recharge.WalletRechargeRequestDTO;
import com.chamo.chamobilletera.dto.wallet.recharge.WalletRechargeResponseDTO;
import com.chamo.chamobilletera.entity.CustomerEntity;
import com.chamo.chamobilletera.entity.PendingTransactionEntity;
import com.chamo.chamobilletera.entity.WalletEntity;
import com.chamo.chamobilletera.enums.TransactionStatus;
import com.chamo.chamobilletera.exception.InsufficientBalanceException;
import com.chamo.chamobilletera.exception.InvalidTokenException;
import com.chamo.chamobilletera.exception.ResourceNotFoundException;
import com.chamo.chamobilletera.repository.CustomerRepository;
import com.chamo.chamobilletera.repository.PendingTransactionRepository;
import com.chamo.chamobilletera.repository.WalletRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class WalletService {

    private final CustomerRepository customerRepository;
    private final WalletRepository walletRepository;
    private final PendingTransactionRepository pendingTransactionRepository;
    private final MailService mailService;
    private final MessageService messageService;

    public ApiResponseDTO<WalletRechargeResponseDTO> recharge(WalletRechargeRequestDTO request) {
        log.info("Recharging wallet for document {}", request.getDocument());

        CustomerEntity customerEntity = customerRepository
                .findByDocumentAndPhone(request.getDocument(), request.getPhone())
                .orElseThrow(() -> new ResourceNotFoundException(messageService.get("customer.not-found")));

        WalletEntity walletEntity = walletRepository.findByCustomer_Id(customerEntity.getId())
                .orElseThrow(() -> new ResourceNotFoundException(messageService.get("customer.not-found")));

        walletEntity.setBalance(walletEntity.getBalance().add(request.getAmount()));
        walletRepository.save(walletEntity);

        WalletRechargeResponseDTO walletRechargeResponseDTO = new WalletRechargeResponseDTO();
        walletRechargeResponseDTO.setDocument(customerEntity.getDocument());
        walletRechargeResponseDTO.setBalance(walletEntity.getBalance());

        ApiResponseDTO<WalletRechargeResponseDTO> apiResponseDTO = new ApiResponseDTO<>();
        apiResponseDTO.setSuccess(true);
        apiResponseDTO.setCode(CodeErrorConstant.SUCCESS);
        apiResponseDTO.setMessage(messageService.get("wallet.recharged"));
        apiResponseDTO.setData(walletRechargeResponseDTO);
        return apiResponseDTO;
    }

    public ApiResponseDTO<WalletPayResponseDTO> pay(WalletPayRequestDTO request) {
        log.info("Starting payment for document {}", request.getDocument());

        CustomerEntity customerEntity = customerRepository
                .findByDocumentAndPhone(request.getDocument(), request.getPhone())
                .orElseThrow(() -> new ResourceNotFoundException(messageService.get("customer.not-found")));

        WalletEntity walletEntity = walletRepository.findByCustomer_Id(customerEntity.getId())
                .orElseThrow(() -> new ResourceNotFoundException(messageService.get("customer.not-found")));

        // check there is enough balance before starting
        if (walletEntity.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(messageService.get("wallet.insufficient-balance"));
        }

        String token = String.format("%06d", new Random().nextInt(999999));
        String sessionId = UUID.randomUUID().toString();

        PendingTransactionEntity pendingTransactionEntity = new PendingTransactionEntity();
        pendingTransactionEntity.setSessionId(sessionId);
        pendingTransactionEntity.setToken(token);
        pendingTransactionEntity.setAmount(request.getAmount());
        pendingTransactionEntity.setCustomer(customerEntity);
        pendingTransactionEntity.setExpiration(LocalDateTime.now().plusMinutes(15));
        pendingTransactionEntity.setStatus(TransactionStatus.PENDING);
        pendingTransactionRepository.save(pendingTransactionEntity);

        // send the token to the customer's email
        mailService.sendToken(customerEntity.getEmail(), token);

        WalletPayResponseDTO walletPayResponseDTO = new WalletPayResponseDTO();
        walletPayResponseDTO.setSessionId(sessionId);
        walletPayResponseDTO.setMessage(messageService.get("payment.initiated"));

        ApiResponseDTO<WalletPayResponseDTO> apiResponseDTO = new ApiResponseDTO<>();
        apiResponseDTO.setSuccess(true);
        apiResponseDTO.setCode(CodeErrorConstant.SUCCESS);
        apiResponseDTO.setMessage(messageService.get("payment.initiated"));
        apiResponseDTO.setData(walletPayResponseDTO);
        return apiResponseDTO;
    }

    public ApiResponseDTO<WalletConfirmResponseDTO> confirmPayment(WalletConfirmRequestDTO request) {
        log.info("Confirming payment for session {}", request.getSessionId());

        PendingTransactionEntity pendingTransactionEntity = pendingTransactionRepository
                .findBySessionId(request.getSessionId())
                .orElseThrow(() -> new InvalidTokenException(messageService.get("payment.token-invalid")));

        // if it is no longer pending it cannot be confirmed again
        if (pendingTransactionEntity.getStatus() != TransactionStatus.PENDING) {
            throw new InvalidTokenException(messageService.get("payment.token-invalid"));
        }

        // the token must match the one we sent
        if (!pendingTransactionEntity.getToken().equals(request.getToken())) {
            throw new InvalidTokenException(messageService.get("payment.token-invalid"));
        }

        // check it has not expired
        if (pendingTransactionEntity.getExpiration().isBefore(LocalDateTime.now())) {
            pendingTransactionEntity.setStatus(TransactionStatus.EXPIRED);
            pendingTransactionRepository.save(pendingTransactionEntity);
            throw new InvalidTokenException(messageService.get("payment.token-invalid"));
        }

        WalletEntity walletEntity = walletRepository
                .findByCustomer_Id(pendingTransactionEntity.getCustomer().getId())
                .orElseThrow(() -> new ResourceNotFoundException(messageService.get("customer.not-found")));

        // just in case we check the balance again before subtracting
        if (walletEntity.getBalance().compareTo(pendingTransactionEntity.getAmount()) < 0) {
            throw new InsufficientBalanceException(messageService.get("wallet.insufficient-balance"));
        }

        walletEntity.setBalance(walletEntity.getBalance().subtract(pendingTransactionEntity.getAmount()));
        walletRepository.save(walletEntity);

        pendingTransactionEntity.setStatus(TransactionStatus.COMPLETED);
        pendingTransactionRepository.save(pendingTransactionEntity);

        WalletConfirmResponseDTO walletConfirmResponseDTO = new WalletConfirmResponseDTO();
        walletConfirmResponseDTO.setSessionId(pendingTransactionEntity.getSessionId());
        walletConfirmResponseDTO.setBalance(walletEntity.getBalance());

        ApiResponseDTO<WalletConfirmResponseDTO> apiResponseDTO = new ApiResponseDTO<>();
        apiResponseDTO.setSuccess(true);
        apiResponseDTO.setCode(CodeErrorConstant.SUCCESS);
        apiResponseDTO.setMessage(messageService.get("payment.confirmed"));
        apiResponseDTO.setData(walletConfirmResponseDTO);
        return apiResponseDTO;
    }

    public ApiResponseDTO<WalletBalanceResponseDTO> getBalance(String document, String phone) {
        log.info("Checking balance for document {}", document);

        CustomerEntity customerEntity = customerRepository
                .findByDocumentAndPhone(document, phone)
                .orElseThrow(() -> new ResourceNotFoundException(messageService.get("customer.not-found")));

        WalletEntity walletEntity = walletRepository.findByCustomer_Id(customerEntity.getId())
                .orElseThrow(() -> new ResourceNotFoundException(messageService.get("customer.not-found")));

        WalletBalanceResponseDTO walletBalanceResponseDTO = new WalletBalanceResponseDTO();
        walletBalanceResponseDTO.setBalance(walletEntity.getBalance());
        walletBalanceResponseDTO.setFullName(customerEntity.getFullName());

        ApiResponseDTO<WalletBalanceResponseDTO> apiResponseDTO = new ApiResponseDTO<>();
        apiResponseDTO.setSuccess(true);
        apiResponseDTO.setCode(CodeErrorConstant.SUCCESS);
        apiResponseDTO.setMessage(messageService.get("wallet.balance-retrieved"));
        apiResponseDTO.setData(walletBalanceResponseDTO);
        return apiResponseDTO;
    }
}
