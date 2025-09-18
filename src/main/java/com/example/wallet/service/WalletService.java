package com.example.wallet.service;


import com.example.wallet.dto.WalletResponse;
import com.example.wallet.model.WalletOperation;
import com.example.wallet.repository.WalletJdbcRepository;
import com.example.wallet.util.exception.InsufficientFundsException;
import com.example.wallet.util.exception.WalletNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletJdbcRepository walletRepository;

    @Transactional
    public WalletResponse updateBalance(UUID walletId, WalletOperation operation, BigDecimal amount) {
        BigDecimal delta = operation == WalletOperation.DEPOSIT ? amount : amount.negate();

        var maybeNewBalance = walletRepository.changeBalance(walletId, delta);
        if (maybeNewBalance.isPresent()) {
            return new WalletResponse(walletId, maybeNewBalance.get());
        }

        if (!walletRepository.exists(walletId)) {
            throw new WalletNotFoundException("Wallet not found: " + walletId);
        } else {
            throw new InsufficientFundsException("Insufficient funds for wallet: " + walletId);
        }
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(UUID walletId) {
        return walletRepository.getBalance(walletId)
                .map(b -> new WalletResponse(walletId, b))
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found: " + walletId));
    }
}
