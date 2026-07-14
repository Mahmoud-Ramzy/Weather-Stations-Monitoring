package org.example;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;

public class Producer {

    public static void produceMessages(int stationId) {
        String bootstrapServers = System.getenv("KAFKA_SERVER");
        Properties properties = new Properties();
        properties.setProperty(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.setProperty(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        WeatherStationMock weatherStation = new WeatherStationMock(stationId, 1);

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(properties)) {
            int i = 0;
            while (true) {
                String message = weatherStation.generateMessage();
                ProducerRecord<String, String> record = new ProducerRecord<>("my-topic", message);

                if (i % 10 != 0) {
                    producer.send(record);
                    System.out.println("Station " + stationId + ": message sent successfully");
                } else {
                    System.out.println("Station " + stationId + ": message dropped");
                }

                Thread.sleep(1000); // Wait for 1 second before sending the next message
                i++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        while (true) {
            int stationId = Integer.parseInt(System.getenv("STATION_ID"));
            produceMessages(stationId);
        }
    }
}
