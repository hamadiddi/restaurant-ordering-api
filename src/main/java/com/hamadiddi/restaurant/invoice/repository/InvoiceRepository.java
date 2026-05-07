package com.hamadiddi.restaurant.invoice.repository;

import com.hamadiddi.restaurant.invoice.entity.Invoice;

import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    boolean existsByOrder(CustomerOrder order);

    Optional<Invoice> findByOrderId(Long orderId);
}