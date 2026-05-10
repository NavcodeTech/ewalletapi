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
import org.wallet.service.dto.TransactionResponse;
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

    @PostMapping("/transfer")
    public String transfer(@RequestParam Long receiverId,
                           @RequestParam BigDecimal amount) {

    	walletHelper.transfer(receiverId, amount);
        return "Transfer successful";
    }
    
    @GetMapping("/wallet-service/history")
    public List<Transaction> getHistory() {

        return walletHelper.getAllTransaction();
    }
    
    @GetMapping("/transactions/{id}")
    public TransactionResponse getTransaction(@PathVariable Long id) {

        return walletHelper.findTransactionById(id);
    }
}
