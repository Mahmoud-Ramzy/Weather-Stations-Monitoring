package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Produced;

import java.util.Properties;

public class Processor {

    public static boolean isValid(String message) {
        int humidity = 0;
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            JsonNode jsonNode = objectMapper.readTree(message);
            humidity = jsonNode.get("weather").get("humidity").asInt();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(humidity);
        return humidity > 70;
    }

    public static String specialMessage(String message) {
        long staton_id = 0;
        int humidity = 0;
        long sno = 0;
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            JsonNode jsonNode = objectMapper.readTree(message);
            staton_id = jsonNode.get("station_id").asLong();
            sno = jsonNode.get("s_no").asLong();
            humidity = jsonNode.get("weather").get("humidity").asInt();
        } catch (Exception e) {
            e.printStackTrace();
        }
        String specialMessage = "station with id " + staton_id + " s_no " + sno + " has humidity " + humidity + "%";
        return specialMessage;
    }

    public static void main(String[] args) {
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "processor");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "127.0.0.1:9092");
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, "org.apache.kafka.common.serialization.Serdes$StringSerde");
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, "org.apache.kafka.common.serialization.Serdes$StringSerde");

        StreamsBuilder builder = new StreamsBuilder();

        builder.stream("my-topic", Consumed.with(Serdes.String(), Serdes.String()))
                .filter((key, value) -> isValid(value))
                .mapValues(value -> specialMessage(value))
                .to("out-topic", Produced.with(Serdes.String(), Serdes.String()));

        KafkaStreams streams = new KafkaStreams(builder.build(), props);
        streams.start();

        Runtime.getRuntime().addShutdownHook(new Thread(streams::close));
    }
}