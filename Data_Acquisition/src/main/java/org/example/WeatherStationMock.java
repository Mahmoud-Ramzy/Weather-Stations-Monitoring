package org.example;

import java.util.Random;

public class WeatherStationMock {

    private Random random;
    private long stationId;
    private long sNo;
    private String batteryStatus;
    private long statusTimestamp;
    private weather weather;

    public WeatherStationMock(long stationId, long sNo) {
        this.stationId = stationId;
        this.sNo = sNo;
        this.random = new Random();
        this.weather = new weather(this.random);
    }

    public String getBatteryStatus() {
        double rand = random.nextDouble();
        //System.out.println(rand);
        if (rand < 0.3) {
            return "low";
        } else if (rand < 0.7) {
            return "medium";
        } else {
            return "high";
        }
    }

    public void setBatteryStatus(String batteryStatus) {
        this.batteryStatus = batteryStatus;
    }

    public String generateMessage() {
        this.batteryStatus = getBatteryStatus();
        this.statusTimestamp = System.currentTimeMillis() / 1000; // Unix timestamp in seconds

        weather.setHumidity(random.nextInt(101));
        weather.setTemperature(random.nextInt(111) - 10);
        weather.setWindSpeed(random.nextInt(101));

        String message = "{" +
                "\"station_id\": " + stationId + "," +
                "\"s_no\": " + sNo + "," +
                "\"battery_status\": \"" + batteryStatus + "\"," +
                "\"status_timestamp\": " + statusTimestamp + "," +
                "\"weather\": {" +
                "\"humidity\": " + weather.humidity + "," +
                "\"temperature\": " + weather.temperature + "," +
                "\"wind_speed\": " + weather.windSpeed +
                "}" +
                "}";
        sNo++; // Increment sNo for the next message
        return message;
    }

    public long getStationId() {
        return stationId;
    }

    public void setStationId(long stationId) {
        this.stationId = stationId;
    }

    public WeatherStationMock.weather getWeather() {
        return weather;
    }

    public void setWeather(WeatherStationMock.weather weather) {
        this.weather = weather;
    }

    public long getStatusTimestamp() {
        return statusTimestamp;
    }

    public void setStatusTimestamp(long statusTimestamp) {
        this.statusTimestamp = statusTimestamp;
    }

    public long getsNo() {
        return sNo;
    }

    public void setsNo(long sNo) {
        this.sNo = sNo;
    }

    public static class weather {
        private int humidity;
        private int temperature;
        private int windSpeed;

        public weather(Random random) {
            this.humidity = random.nextInt(101); // Random humidity between 0 and 100
            this.temperature = random.nextInt(111) - 10; // Random temperature between -10 to 100
            this.windSpeed = random.nextInt(101);
        }

        public int getWindSpeed() {
            return windSpeed;
        }

        public void setWindSpeed(int windSpeed) {
            this.windSpeed = windSpeed;
        }

        public int getTemperature() {
            return temperature;
        }

        public void setTemperature(int temperature) {
            this.temperature = temperature;
        }

        public int getHumidity() {
            return humidity;
        }

        public void setHumidity(int humidity) {
            this.humidity = humidity;
        }
    }
}