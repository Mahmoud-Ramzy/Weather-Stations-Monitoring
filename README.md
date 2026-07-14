# 🌦️ Weather Stations Monitoring

A distributed real-time weather monitoring platform built as part of the **Designing Data Intensive Applications** course.

The system simulates multiple IoT weather stations that continuously stream weather readings to a central processing system using Apache Kafka.

The collected data is processed in real-time, archived as Parquet files, indexed for analytics, and stored in a BitCask implementation for ultra-fast retrieval of the latest station status.

---

# ✨ Features

- Simulate multiple IoT weather stations
- Real-time event streaming using Apache Kafka
- Weather event processing using Kafka Streams
- Rain detection processor
- BitCask implementation for latest station state
- Historical data archiving into Apache Parquet
- Elasticsearch indexing
- Kibana dashboards
- Dockerized services
- Kubernetes deployment
- Performance profiling using Java Flight Recorder

---

# 🏗️ System Architecture

Weather Stations

↓

Apache Kafka

↓

Kafka Processor

↓

Central Station

├── BitCask Storage

├── Parquet Archive

└── Elasticsearch

↓

Kibana Dashboard

---

# ⚙️ Technologies

- Java
- Apache Kafka
- Kafka Streams
- Elasticsearch
- Kibana
- Apache Parquet
- Docker
- Kubernetes
- Java Flight Recorder
- BitCask
- Maven

---

# 📊 Weather Station Simulation

Each weather station generates a reading every second.

Each reading contains:

- Station ID
- Sequence Number
- Battery Status
- Timestamp
- Temperature
- Humidity
- Wind Speed

The simulator also reproduces realistic behavior:

- 30% Low Battery
- 40% Medium Battery
- 30% High Battery
- 10% Random Message Loss

---

# ⚡ Stream Processing

Incoming events are consumed by Kafka Streams.

The processor continuously detects rainfall events whenever:

Humidity > 70%

Detected rain events are published to a dedicated Kafka topic for downstream consumers.

---

# 💾 BitCask Storage Engine

The project includes a custom implementation of BitCask.

Features:

- Append-only log segments
- In-memory key directory
- Hint files
- Scheduled compaction
- Fast recovery
- Constant-time lookup for latest station status

---

# 📂 Historical Data Archiving

Every incoming reading is archived into Apache Parquet.

Data is partitioned by:

- Station ID
- Timestamp

Batch writing is used to reduce disk I/O overhead.

---

# 📈 Analytics

Historical weather data is indexed into Elasticsearch.

Using Kibana dashboards the system visualizes:

- Battery distribution
- Dropped messages
- Weather history
- Station statistics

---

# 🐳 Deployment

The entire platform runs inside Docker containers orchestrated by Kubernetes.

Components include:

- 10 Weather Stations
- Kafka
- ZooKeeper
- Central Station
- Elasticsearch
- Kibana

---

# 🚀 Performance Profiling

Java Flight Recorder (JFR) was used to analyze the Central Station.

Collected metrics include:

- Top memory-consuming classes
- Garbage Collection pauses
- Maximum GC duration
- File I/O operations

---

# 📁 Project Structure

```
Weather-Stations-Monitoring
│
├── WeatherStation
├── KafkaProducer
├── KafkaProcessor
├── CentralStation
├── BitCask
├── Parquet
├── Docker
├── Kubernetes
├── Report
└── Screenshots
```

---

# 📷 Screenshots

- Kibana Dashboard
- Docker Containers
- Kubernetes Pods
- JFR Analysis
- Parquet Files
- BitCask Storage

---

# 🚀 Getting Started

```bash
git clone https://github.com/username/weather-monitoring.git

cd weather-monitoring

docker compose up

kubectl apply -f k8s.yaml
```

---

# 📌 Future Improvements

- Open Meteo API Integration
- Dead Letter Queue
- Claim Check Pattern
- Idempotent Receiver
- Horizontal Scaling
- Prometheus Monitoring
- Grafana Dashboards

---

# 👨‍💻 Author

Mahmoud Mohamed Mahmoud Ramzy

Computer & Systems Engineering
Alexandria University
