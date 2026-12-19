package org.wallet.service.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.wallet.service.entity.WalletPaymentOrder;

import java.util.Optional;

public interface WalletPaymentOrderRepository
        extends JpaRepository<WalletPaymentOrder, Long> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM WalletPaymentOrder p WHERE p.razorpayOrderId = :orderId")
    Optional<WalletPaymentOrder> findByRazorpayOrderIdForUpdate(
            @Param("orderId") String orderId);

    Optional<WalletPaymentOrder> findByRazorpayOrderId(
            String razorpayOrderId
    );
}
