package com.tp8.demo.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tp8.demo.model.DlqMessage;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

public class DlqConsumer {

    private final KafkaConsumer<String, String> consumer;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DlqConsumer(String bootstrapServers, String dlqTopic) {
        Properties props = new Properties();
        props.put("bootstrap.servers", bootstrapServers);
        props.put("group.id", "dlq-monitor-group");
        props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("auto.offset.reset", "earliest");

        this.consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList(dlqTopic));
    }

    public void run() {
        System.out.println("DlqConsumer started...");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));

            for (ConsumerRecord<String, String> record : records) {
                try {
                    DlqMessage dlqMessage = objectMapper.readValue(record.value(), DlqMessage.class);
                    System.out.println("DLQ message received: " + dlqMessage);
                } catch (Exception e) {
                    System.err.println("Failed to parse DLQ message: " + record.value());
                    e.printStackTrace();
                }
            }
        }
    }
}
