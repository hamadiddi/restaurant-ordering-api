package com.hamadiddi.restaurant.notification.service;

import com.hamadiddi.restaurant.notification.dto.OrderStatusEventResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class OrderNotificationService {

    private final List<SseEmitter> staffEmitters = new CopyOnWriteArrayList<>();
    private final Map<Long, List<SseEmitter>> orderEmitters = new ConcurrentHashMap<>();

    public SseEmitter subscribeToStaffOrderUpdates() {
        SseEmitter emitter = new SseEmitter(0L);
        staffEmitters.add(emitter);
        emitter.onCompletion(() -> staffEmitters.remove(emitter));
        emitter.onTimeout(() -> staffEmitters.remove(emitter));
        emitter.onError(error -> staffEmitters.remove(emitter));
        return emitter;
    }

    public SseEmitter subscribeToCustomerOrderUpdates(Long orderId) {
        SseEmitter emitter = new SseEmitter(0L);
        orderEmitters.computeIfAbsent(orderId, key -> new CopyOnWriteArrayList<>()).add(emitter);
        emitter.onCompletion(() -> removeOrderEmitter(orderId, emitter));
        emitter.onTimeout(() -> removeOrderEmitter(orderId, emitter));
        emitter.onError(error -> removeOrderEmitter(orderId, emitter));
        return emitter;
    }

    public void publishOrderStatusChanged(OrderStatusEventResponse event) {
        sendToEmitters(staffEmitters, event);
        sendToEmitters(orderEmitters.getOrDefault(event.getOrderId(), List.of()), event);
    }

    private void sendToEmitters(List<SseEmitter> emitters, OrderStatusEventResponse event) {
        emitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event()
                        .name("order-status-changed")
                        .data(event));
            } catch (IOException ex) {
                emitter.completeWithError(ex);
                emitters.remove(emitter);
            }
        });
    }

    private void removeOrderEmitter(Long orderId, SseEmitter emitter) {
        List<SseEmitter> emitters = orderEmitters.get(orderId);

        if (emitters == null) {
            return;
        }

        emitters.remove(emitter);

        if (emitters.isEmpty()) {
            orderEmitters.remove(orderId);
        }
    }
}
