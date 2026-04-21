package com.bntender.service;

import com.bntender.model.Order;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores finalized purchase transactions.
 */
public class OrderHistoryService {

    public static class OrderRecord {
        private final Order order;
        private final String timestamp;

        public OrderRecord(Order order) {
            this.order = order;
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy HH:mm:ss"));
        }

        public Order getOrder() { return order; }
        public String getTimestamp() { return timestamp; }
    }

    private final List<OrderRecord> history = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public void archiveOrder(Order order) {
        history.add(0, new OrderRecord(order)); // add to top
        notifyListeners();
    }

    public List<OrderRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void addListener(Runnable r) {
        listeners.add(r);
    }

    private void notifyListeners() {
        listeners.forEach(Runnable::run);
    }
}
