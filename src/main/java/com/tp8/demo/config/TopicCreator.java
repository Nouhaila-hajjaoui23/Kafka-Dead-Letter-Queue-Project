package com.tp8.demo.config;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;

import java.util.Arrays;
import java.util.Properties;
import java.util.concurrent.ExecutionException;

public class TopicCreator {

    public static void createTopics() {
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");

        try (AdminClient adminClient = AdminClient.create(props)) {
            NewTopic mainTopic = new NewTopic("orders", 1, (short) 1);
            NewTopic dlqTopic = new NewTopic("orders-dlq", 1, (short) 1);

            adminClient.createTopics(Arrays.asList(mainTopic, dlqTopic)).all().get();

            System.out.println("Topics created: orders, orders-dlq");
        } catch (ExecutionException e) {
            if (e.getCause().getMessage().contains("already exists")) {
                System.out.println("Topics already exist, skipping creation.");
            } else {
                e.printStackTrace();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        createTopics();
    }
}