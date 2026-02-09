*Kafka Dead Letter Queue (DLQ) Project*
- A **Spring Boot** demo project illustrating **Kafka messaging** with a **Dead Letter Queue (DLQ)** pattern.  
This project reads messages from a JSONL file (`orders.jsonl`), validates them, and automatically routes invalid messages to a DLQ.


## Project Structure
```text
src/
└── main/
    ├── java/
    │   └── com/
    │       └── tp8/
    │           └── demo/
    │               ├── config/
    │               │   ├── KafkaConfig.java               # Producer & consumer beans configuration
    │               │   └── TopicCreator.java              # Automatic Kafka topic creation
    │               ├── consumer/
    │               │   ├── MainConsumer.java              # Consumes valid messages
    │               │   └── DlqConsumer.java               # Consumes invalid messages from DLQ
    │               ├── model/
    │               │   ├── Order.java                     # Main message entity
    │               │   └── DlqMessage.java                # DLQ message entity
    │               └── service/
    │                   ├── MessageProducerService.java    # Service for sending orders to Kafka
    │                   └── OrderValidator.java            # Validates messages; invalid messages go to DLQ
    │               ├── DemoApplication.java               # Spring Boot application entry point
    │               └── MainProducer.java                  # Reads orders.jsonl and produces messages to Kafka
    └── resources/
        └── orders.jsonl        # JSON file containing messages to process
```


## Project Info
- Group ID: com.tp8
- Artifact ID: demo
- Version: 0.0.1-SNAPSHOT
- Description: Demo project for Spring Boot with Kafka


## Features
- Reads messages from **`orders.jsonl`** and produces them to Kafka topics using `MainProducer`.  
- Handles **malformed JSON lines**: lines that cannot be parsed can be optionally sent directly to the DLQ.  
- Validates messages using `OrderValidator`; invalid messages are routed to the **Dead Letter Queue (DLQ)**.  
- Consumes **valid messages** with `MainConsumer`.  
- Consumes **invalid messages** from the DLQ using `DlqConsumer`.  
- Automatic Kafka topic creation via `TopicCreator`.  
- Configuration of producers and consumers handled in `KafkaConfig`.  


## Requirements
- Java 17+
- Maven 3.6+
- Apache Kafka 3.8.1 (locally)
- Spring Boot 3.4.2


## Getting Started
1.Clone the repository
```text
git clone https://github.com/Nouhaila-hajjaoui23/Kafka-Dead-Letter-Queue-Project.git
cd Kafka-Dead-Letter-Queue-Project
```
2.Build the project
```text
mvn clean install
```
3.Start Kafka (Either locally or via Docker).
- Ensure default topics exist or let TopicCreator auto-create them.
- Default topic names are configured in KafkaConfig.

4.Run the application
```text
mvn spring-boot:run
```
5.Process messages from JSON
- MessageProducerService automatically reads messages from the JSON file and sends them to Kafka.
- OrderValidator applies validation rules: valid messages go to MainConsumer, invalid messages are routed to DLQ.

6.Check consumers
- MainConsumer processes valid messages.
- DlqConsumer processes invalid messages from the DLQ.


## Notes
- Demonstrates file-based message ingestion with Kafka DLQ.
- Ensures no messages are lost, even if validation fails.
- Suitable as a reference implementation for Spring Boot + Kafka DLQ projects.


## References
1.Spring Boot Kafka Documentation
2.Kafka Dead Letter Queue Pattern Explained


## Author
Nouhaila Hajjaoui
