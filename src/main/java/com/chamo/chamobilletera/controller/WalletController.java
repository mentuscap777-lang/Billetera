package com.chamo.chamobilletera.controller;

import com.chamo.chamobilletera.dto.ApiResponseDTO;
import com.chamo.chamobilletera.dto.wallet.balance.WalletBalanceResponseDTO;
import com.chamo.chamobilletera.dto.wallet.confirm.WalletConfirmRequestDTO;
import com.chamo.chamobilletera.dto.wallet.confirm.WalletConfirmResponseDTO;
import com.chamo.chamobilletera.dto.wallet.pay.WalletPayRequestDTO;
import com.chamo.chamobilletera.dto.wallet.pay.WalletPayResponseDTO;
import com.chamo.chamobilletera.dto.wallet.recharge.WalletRechargeRequestDTO;
import com.chamo.chamobilletera.dto.wallet.recharge.WalletRechargeResponseDTO;
import com.chamo.chamobilletera.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/recharge")
    public ResponseEntity<ApiResponseDTO<WalletRechargeResponseDTO>> recharge(@Valid @RequestBody WalletRechargeRequestDTO request) {
        ApiResponseDTO<WalletRechargeResponseDTO> apiResponseDTO = walletService.recharge(request);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponseDTO);
    }

    @PostMapping("/pay")
    public ResponseEntity<ApiResponseDTO<WalletPayResponseDTO>> pay(@Valid @RequestBody WalletPayRequestDTO request) {
        ApiResponseDTO<WalletPayResponseDTO> apiResponseDTO = walletService.pay(request);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponseDTO);
    }

    @PostMapping("/confirm-payment")
    public ResponseEntity<ApiResponseDTO<WalletConfirmResponseDTO>> confirmPayment(@Valid @RequestBody WalletConfirmRequestDTO request) {
        ApiResponseDTO<WalletConfirmResponseDTO> apiResponseDTO = walletService.confirmPayment(request);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponseDTO);
    }

    @GetMapping("/balance")
    public ResponseEntity<ApiResponseDTO<WalletBalanceResponseDTO>> balance(@RequestParam String document, @RequestParam String phone) {
        ApiResponseDTO<WalletBalanceResponseDTO> apiResponseDTO = walletService.getBalance(document, phone);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponseDTO);
    }
}
