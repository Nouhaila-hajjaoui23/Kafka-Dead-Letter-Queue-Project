package com.tp8.demo.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import com.tp8.demo.config.KafkaConfig;
// import the validator
import com.tp8.demo.model.Order;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import com.tp8.demo.model.DlqMessage;
import com.tp8.demo.service.MessageProducerService;
import com.tp8.demo.service.OrderValidator;
import com.tp8.demo.service.OrderValidator.ValidationResult;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

public class MainConsumer {

    private final KafkaConsumer<String, String> consumer;
    private final MessageProducerService producerService;
    private final OrderValidator validator = new OrderValidator();

    public MainConsumer(String bootstrapServers, String topic, MessageProducerService producerService) {
        this.producerService = producerService;

        Properties props = new Properties();
        props.put("bootstrap.servers", bootstrapServers);
        props.put("group.id", "orders-validator-group");
        props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("auto.offset.reset", "earliest");

        this.consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList(topic));
    }

    public void run() {
        System.out.println("MainConsumer started...");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));

            for (ConsumerRecord<String, String> record : records) {
                ValidationResult result = validator.validate(record.value());

                if (result.isValid()) {
                    Order order = result.getOrder();
                    producerService.sendOrder(order); // send valid order to main topic
                    System.out.println("Valid order sent: " + order);
                } else {
                    DlqMessage dlqMessage = result.getDlqMessage();
                    producerService.sendToDlq(dlqMessage); // send invalid order to DLQ
                    System.out.println("Invalid order sent to DLQ: " + dlqMessage);
                }
            }
        }
    }
}