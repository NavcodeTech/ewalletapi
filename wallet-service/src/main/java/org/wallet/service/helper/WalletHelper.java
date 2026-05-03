package org.wallet.service.helper;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.wallet.service.entity.Wallet;
import org.wallet.service.repository.WalletRepository;

import jakarta.transaction.Transactional;

@Service
public class WalletHelper {
	
	@Autowired
	private WalletRepository walletRepository;
    @Autowired
    private SecurityUtil securityUtil;
	
	public BigDecimal getBalance() {

    	Long userId = securityUtil.getCurrentUserId();

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

	    return wallet.getBalance();
	}
	
	@Transactional
	public void addMoney(BigDecimal amount) {

	    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new RuntimeException("Amount must be positive");
	    }

	    Long userId = securityUtil.getCurrentUserId();

	    Wallet wallet = walletRepository.findByUserId(userId)
	            .orElseGet(() -> {
	                Wallet newWallet = new Wallet();
	                newWallet.setUserId(userId);
	                newWallet.setBalance(BigDecimal.ZERO);
	                return walletRepository.save(newWallet);
	            });


	    wallet.setBalance(wallet.getBalance().add(amount));

	    walletRepository.save(wallet);
	}
	
	@Transactional
	public void transfer(Long receiverUserId, BigDecimal amount) {

	    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new RuntimeException("Invalid amount");
	    }

	    Long sender = securityUtil.getCurrentUserId();

	    Wallet senderWallet = walletRepository.findByUserId(sender)
	            .orElseThrow(() -> new RuntimeException("Sender wallet not found"));

	    Wallet receiverWallet = walletRepository.findByUserId(receiverUserId)
	            .orElseThrow(() -> new RuntimeException("Receiver wallet not found"));

	    if (senderWallet.getBalance().compareTo(amount) < 0) {
	        throw new RuntimeException("Insufficient balance");
	    }

	    // 💥 CORE LOGIC
	    senderWallet.setBalance(senderWallet.getBalance().subtract(amount));
	    receiverWallet.setBalance(receiverWallet.getBalance().add(amount));

	    walletRepository.save(senderWallet);
	    walletRepository.save(receiverWallet);
	}
	
	
}
