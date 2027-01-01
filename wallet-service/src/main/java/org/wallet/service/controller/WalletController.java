package org.wallet.service.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.wallet.service.dto.TransactionHistoryResponse;
import org.wallet.service.dto.TransactionResponse;
import org.wallet.service.dto.WalletAccountResponse;
import org.wallet.service.dto.WalletDashboardResponse;
import org.wallet.service.entity.Transaction;
import org.wallet.service.helper.WalletHelper;

@RestController
@RequestMapping("/wallet-service")
public class WalletController {
	
	@Autowired
	WalletHelper walletHelper;
	
	@GetMapping("/balance")
    public BigDecimal getBalance() {
        return walletHelper.getBalance();
    }

    @PostMapping("/add-money")
    public TransactionResponse addMoney(@RequestParam BigDecimal amount) {
        return walletHelper.addMoney(amount);
    }
    
    @PostMapping("/debit")
    public TransactionResponse debit(@RequestParam BigDecimal amount) {
        return walletHelper.debitMoney(amount);
    }

    @PostMapping("/transfer")
    public TransactionResponse transfer(@RequestParam Long receiverId,
                           @RequestParam BigDecimal amount) {
        return walletHelper.transfer(receiverId, amount);
    }
    
    @GetMapping("/history")
    public List<TransactionHistoryResponse> getHistory() {

        return walletHelper.getAllTransaction();
    }
    
    @GetMapping("/transactions/{id}")
    public TransactionResponse getTransaction(@PathVariable Long id) {

        return walletHelper.findTransactionById(id);
    }
    
    @GetMapping("/transactions/user/{userId}")
    public List<Transaction> getUserTransaction(@PathVariable Long userId) {
        return walletHelper.findTransactionByUser(userId);
    }

    @GetMapping("/wallet-details")
    public WalletDashboardResponse getMyWalletDetails() {
        return walletHelper.getCurrentUserWalletDetails();
    }

    @PostMapping("/wallet")
    public WalletDashboardResponse createMyWallet() {
        return walletHelper.createCurrentUserWallet();
    }

    @GetMapping("/accounts/me")
    public WalletAccountResponse getMyAccountDetails() {
        return walletHelper.getCurrentUserAccountDetails();
    }
}
