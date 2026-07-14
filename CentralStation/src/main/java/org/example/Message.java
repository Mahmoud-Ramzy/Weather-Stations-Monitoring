package org.example;

import org.codehaus.jackson.annotate.JsonProperty;

public class Message {
    private long station_id;
    private long s_no;
    private String battery_status;
    private long status_timestamp;
    private Weather weather;

    public Message() {

    }

    public Message(int stationId, int sequenceNumber, String batteryStatus, long timestamp, Weather weather) {
        this.station_id = stationId;
        this.s_no = sequenceNumber;
        this.battery_status = batteryStatus;
        this.status_timestamp = timestamp;
        this.weather = weather;
    }

    public long getStation_id() {
        return station_id;
    }

    public long getS_no() {
        return s_no;
    }

    public String getBattery_status() {
        return battery_status;
    }

    public long getStatus_timestamp() {
        return status_timestamp;
    }

    public Weather getWeather() {
        return weather;
    }

    class Weather {
        private int humidity;
        private int temperature;
        @JsonProperty("wind_speed")
        private int wind_speed;


        public Weather() {
        }

        public Weather(int humidity, int temperature, int windSpeed) {
            this.humidity = humidity;
            this.temperature = temperature;
            this.wind_speed = windSpeed;
        }

        public int getHumidity() {
            return humidity;
        }

        public int getTemperature() {
            return temperature;
        }

        public int getWindSpeed() {
            return wind_speed;
        }

    }
}