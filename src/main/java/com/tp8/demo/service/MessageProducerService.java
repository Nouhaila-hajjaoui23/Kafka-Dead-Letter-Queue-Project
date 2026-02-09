package com.tp8.demo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import com.tp8.demo.model.DlqMessage;
import com.tp8.demo.model.Order;
import java.util.Properties;

public class MessageProducerService {

    private final KafkaProducer<String, String> producer;
    private final String mainTopic;
    private final String dlqTopic;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MessageProducerService(String bootstrapServers, String mainTopic, String dlqTopic) {
        this.mainTopic = mainTopic;
        this.dlqTopic = dlqTopic;

        Properties props = new Properties();
        props.put("bootstrap.servers", bootstrapServers);
        props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");

        this.producer = new KafkaProducer<>(props);
    }

    public void sendOrder(Order order) {
        try {
            String value = objectMapper.writeValueAsString(order);
            producer.send(new ProducerRecord<>(mainTopic, order.getOrderId(), value));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendToDlq(DlqMessage dlqMessage) {
        try {
            String value = objectMapper.writeValueAsString(dlqMessage);
            producer.send(new ProducerRecord<>(dlqTopic, null, value));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close() {
        producer.close();
    }
}