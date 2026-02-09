package com.tp8.demo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tp8.demo.model.DlqMessage;
import com.tp8.demo.model.Order;

public class OrderValidator {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ValidationResult validate(String jsonLine) {
        try {
            Order order = objectMapper.readValue(jsonLine, Order.class);

            if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
                return ValidationResult.invalid(jsonLine, "Missing orderId");
            }
            if (order.getUserId() == null || order.getUserId().isEmpty()) {
                return ValidationResult.invalid(jsonLine, "Missing userId");
            }
            if (order.getAmount() == null || order.getAmount() <= 0) {
                return ValidationResult.invalid(jsonLine, "Invalid amount (must be > 0)");
            }

            return ValidationResult.valid(order);

        } catch (Exception e) {
            return ValidationResult.invalid(jsonLine, "Malformed JSON: " + e.getMessage());
        }
    }

    // Inner static class to return either a valid Order or a DLQ message
    public static class ValidationResult {
        private final Order order;
        private final DlqMessage dlqMessage;

        private ValidationResult(Order order, DlqMessage dlqMessage) {
            this.order = order;
            this.dlqMessage = dlqMessage;
        }

        public static ValidationResult valid(Order order) {
            return new ValidationResult(order, null);
        }

        public static ValidationResult invalid(String rawMessage, String reason) {
            return new ValidationResult(null, new DlqMessage(rawMessage, reason));
        }

        public boolean isValid() {
            return order != null;
        }

        public Order getOrder() {
            return order;
        }

        public DlqMessage getDlqMessage() {
            return dlqMessage;
        }
    }

}
