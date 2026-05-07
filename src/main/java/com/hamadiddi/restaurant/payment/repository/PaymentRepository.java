package com.hamadiddi.restaurant.payment.repository;

import com.hamadiddi.restaurant.invoice.entity.Invoice;
import com.hamadiddi.restaurant.payment.entity.Payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByInvoice(Invoice invoice);

    @Query("""
            SELECT COALESCE(SUM(p.amountPaid), 0)
            FROM Payment p
            WHERE p.paidAt BETWEEN :start AND :end
            """)
    BigDecimal getTodayRevenue(LocalDateTime start, LocalDateTime end);
}