package com.hamadiddi.restaurant.payment.dto;

import com.hamadiddi.restaurant.common.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreatePaymentRequest {
    @NotNull(message = "is required")
    private PaymentMethod paymentMethod;

    @NotNull(message = "is required")
    @Positive(message = "must be greater than zero")
    private BigDecimal amountPaid;
}
