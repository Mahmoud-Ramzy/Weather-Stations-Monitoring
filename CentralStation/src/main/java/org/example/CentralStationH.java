package org.example;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.codehaus.jackson.map.ObjectMapper;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

public class CentralStationH {
    public static void main(String[] args) {
        String bootstrapServers = System.getenv("KAFKA_SERVER");
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "GROUP_ID");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        // Create Kafka consumer
        ObjectMapper mapper = new ObjectMapper();
        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        final String TOPIC = "my-topic";
        final String PARQUET_PATH = System.getenv("PARQUET_PATH");
        final String BITCASK_PATH = System.getenv("BITCASK_PATH");

        Bitcask B = new Bitcask(BITCASK_PATH, 10);
        consumer.subscribe(Collections.singletonList(TOPIC));
        ParquetOp parquetInputHandler = new ParquetOp(100);

        while (true) {
            try {
                ConsumerRecords<String, String> recordsBatch = consumer.poll(Duration.ofSeconds(1));
                for (ConsumerRecord<String, String> record : recordsBatch) {
                    // Parse the message into a GenericRecord
                    Message message = mapper.readValue(record.value(), Message.class);

                    parquetInputHandler.messagesConsumer(message, PARQUET_PATH);

                    B.appendRecord(String.valueOf(message.getStation_id()), record.value());

                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

}