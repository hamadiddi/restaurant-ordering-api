package com.hamadiddi.restaurant.order.service;

import com.hamadiddi.restaurant.auth.service.CurrentUserService;
import com.hamadiddi.restaurant.order.entity.CustomerOrder;
import com.hamadiddi.restaurant.order.entity.OrderItem;
import com.hamadiddi.restaurant.order.repository.CustomerOrderRepository;
import com.hamadiddi.restaurant.order.repository.OrderItemRepository;

import com.hamadiddi.restaurant.common.InvoiceStatus;
import com.hamadiddi.restaurant.common.OrderStatus;
import com.hamadiddi.restaurant.exception.BadRequestException;
import com.hamadiddi.restaurant.exception.ResourceNotFoundException;
import com.hamadiddi.restaurant.invoice.entity.Invoice;
import com.hamadiddi.restaurant.invoice.repository.InvoiceRepository;
import com.hamadiddi.restaurant.invoice.dto.InvoiceResponse;
import com.hamadiddi.restaurant.order.dto.CustomerOrderTrackingResponse;
import com.hamadiddi.restaurant.order.dto.OrderItemResponse;
import com.hamadiddi.restaurant.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CashierOrderService {

        private final CustomerOrderRepository customerOrderRepository;
        private final OrderItemRepository orderItemRepository;
        private final InvoiceRepository invoiceRepository;
        private final OrderStatusHistoryService historyService;
        private final CurrentUserService currentUserService;

        public List<OrderResponse> getConfirmedOrders() {
                return customerOrderRepository
                                .findByStatusOrderByCreatedAtDesc(OrderStatus.CONFIRMED_BY_WAITER)
                                .stream()
                                .map(order -> mapToOrderResponse(order,
                                                orderItemRepository.findByOrderId(order.getId())))
                                .toList();
        }

        public List<OrderResponse> getInvoiceGeneratedOrders() {
                return customerOrderRepository
                                .findByStatusOrderByCreatedAtDesc(OrderStatus.INVOICE_GENERATED)
                                .stream()
                                .map(order -> mapToOrderResponse(order,
                                                orderItemRepository.findByOrderId(order.getId())))
                                .toList();
        }

        @Transactional
        public InvoiceResponse generateInvoice(Long orderId) {
                CustomerOrder order = customerOrderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                if (order.getStatus() != OrderStatus.CONFIRMED_BY_WAITER) {
                        throw new BadRequestException("Only confirmed orders can generate invoice");
                }

                if (invoiceRepository.existsByOrder(order)) {
                        throw new BadRequestException("Invoice already generated for this order");
                }

                currentUserService.getCurrentUser().ifPresent(order::setCashier);

                Invoice invoice = Invoice.builder()
                                .invoiceNumber(generateInvoiceNumber())
                                .order(order)
                                .totalAmount(order.getTotalAmount())
                                .status(InvoiceStatus.UNPAID)
                                .build();

                Invoice savedInvoice = invoiceRepository.save(invoice);

                CustomerOrder savedOrder = historyService.changeStatus(
                                order,
                                OrderStatus.INVOICE_GENERATED,
                                currentUserService.getCurrentUsernameOrDefault("CASHIER"),
                                "Cashier generated invoice");

                return mapToInvoiceResponse(savedInvoice);
        }

        @Transactional
        public OrderResponse sendToKitchen(Long orderId) {
                CustomerOrder order = customerOrderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                if (order.getStatus() != OrderStatus.INVOICE_GENERATED) {
                        throw new BadRequestException("Only invoice generated orders can be sent to kitchen");
                }

                CustomerOrder saved = historyService.changeStatus(
                                order,
                                OrderStatus.SENT_TO_KITCHEN,
                                currentUserService.getCurrentUsernameOrDefault("CASHIER"),
                                "Cashier sent order to kitchen");

                List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

                return mapToOrderResponse(saved, items);
        }

        public InvoiceResponse getInvoiceByOrderId(Long orderId) {
                Invoice invoice = invoiceRepository.findByOrderId(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for this order"));

                return mapToInvoiceResponse(invoice);
        }

        private InvoiceResponse mapToInvoiceResponse(Invoice invoice) {
                return InvoiceResponse.builder()
                                .id(invoice.getId())
                                .invoiceNumber(invoice.getInvoiceNumber())
                                .orderId(invoice.getOrder().getId())
                                .orderNumber(invoice.getOrder().getOrderNumber())
                                .tableNumber(invoice.getOrder().getTable().getTableNumber())
                                .totalAmount(invoice.getTotalAmount())
                                .invoiceStatus(invoice.getStatus())
                                .orderStatus(invoice.getOrder().getStatus())
                                .generatedAt(invoice.getGeneratedAt())
                                .build();
        }

        private OrderResponse mapToOrderResponse(CustomerOrder order, List<OrderItem> items) {
                List<OrderItemResponse> itemResponses = items.stream()
                                .map(item -> OrderItemResponse.builder()
                                                .menuItemId(item.getMenuItem().getId())
                                                .menuItemName(item.getMenuItem().getName())
                                                .quantity(item.getQuantity())
                                                .unitPrice(item.getUnitPrice())
                                                .subtotal(item.getSubtotal())
                                                .note(item.getNote())
                                                .build())
                                .toList();

                return OrderResponse.builder()
                                .id(order.getId())
                                .orderNumber(order.getOrderNumber())
                                .tableNumber(order.getTable().getTableNumber())
                                .status(order.getStatus())
                                .waiterUsername(order.getWaiter() != null ? order.getWaiter().getUsername() : null)
                                .cashierUsername(order.getCashier() != null ? order.getCashier().getUsername() : null)
                                .chefUsername(order.getChef() != null ? order.getChef().getUsername() : null)
                                .totalAmount(order.getTotalAmount())
                                .customerNote(order.getCustomerNote())
                                .createdAt(order.getCreatedAt())
                                .items(itemResponses)
                                .build();
        }

        private String generateInvoiceNumber() {
                return "INV-" + Year.now().getValue() + "-" + UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                                .toUpperCase();
        }
}
