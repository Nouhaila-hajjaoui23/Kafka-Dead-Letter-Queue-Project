package com.tp8.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tp8.demo.model.Order;
import com.tp8.demo.service.MessageProducerService;
import java.io.BufferedReader;
import java.io.FileReader;

public class MainProducer {

    public static void main(String[] args) {
        String bootstrapServers = "localhost:9092";
        String mainTopic = "orders";
        String dlqTopic = "orders-dlq";

        MessageProducerService producerService = new MessageProducerService(bootstrapServers, mainTopic, dlqTopic);

        try (BufferedReader reader = new BufferedReader(new FileReader("resources/orders.jsonl"))) {
            ObjectMapper objectMapper = new ObjectMapper();
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Order order = objectMapper.readValue(line, Order.class);
                    producerService.sendOrder(order);
                } catch (Exception e) {
                    System.out.println("Malformed JSON, sending to DLQ: " + line);
                    // You can send a DlqMessage here if you want
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            producerService.close();
        }
    }
}