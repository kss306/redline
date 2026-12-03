package de.redline.backend.repository;

import de.redline.backend.entity.PaymentTransactionEntity;
import de.redline.backend.entity.RentalBookingEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransactionEntity, Long> {

    List<PaymentTransactionEntity> findByBooking(RentalBookingEntity booking);

    List<PaymentTransactionEntity> findByTenantAndPaymentStatus(TenantEntity tenant, String paymentStatus);

    Optional<PaymentTransactionEntity> findByTransactionRef(String transactionRef);
}
