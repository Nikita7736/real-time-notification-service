# 🚀 Real-Time Notification Service

A production-style distributed notification platform built using **Spring Boot, WebSockets, Apache Kafka, Redis Pub/Sub, Docker, and Prometheus**.

The system supports real-time notification delivery for both direct users and topic subscribers while demonstrating modern distributed systems concepts such as event-driven architecture, horizontal scalability, observability, and fault-tolerant message processing.

---

## ✨ Features

* Real-time notification delivery using WebSocket/STOMP
* Durable event processing with Apache Kafka
* Multi-instance notification fanout using Redis Pub/Sub
* User and topic-based subscription management
* Dead Letter Queue (DLT) support for failed events
* Prometheus & Micrometer monitoring
* Dockerized distributed deployment
* Horizontal scalability support
* Retry handling and fault tolerance
* Production-oriented architecture

---

## 🏗️ Architecture

```text
React Client
   │
   ▼
STOMP over SockJS
   │
   ▼
Spring WebSocket Gateway
   │
   ▼
Notification API
   │
   ▼
Kafka Producer
   │
   ▼
Kafka Topic (Partitioned)
   │
   ▼
Kafka Consumer Group
   │
   ▼
Redis Pub/Sub Fanout
   │
   ▼
Gateway Instances
   │
   ▼
Connected Users
```

---

## 🛠️ Tech Stack

### Backend

* Java 17
* Spring Boot
* Spring WebSocket (STOMP)
* Spring Kafka
* Redis

### Frontend

* React
* TypeScript
* Vite
* Tailwind CSS

### Infrastructure

* Apache Kafka
* Zookeeper
* Redis
* Nginx
* Docker Compose
* Prometheus

### Monitoring

* Micrometer
* Prometheus

---

## 📂 Project Structure

```text
real-time-notification-service/
│
├── backend/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── Dockerfile
│   └── package.json
│
├── infrastructure/
│   ├── nginx/
│   ├── prometheus/
│   └── docker-compose.yml
│
├── .gitignore
└── README.md
```

---

## ⚙️ Core Components

### WebSocket Gateway

* STOMP endpoint (`/ws`)
* User-scoped messaging
* Connection lifecycle tracking
* Heartbeats and reconnect support

### Kafka Event Pipeline

* Topic: `notification.events.v1`
* Dead Letter Topic support
* Retry handling
* Partition-based ordering

### Redis Fanout Layer

* Inter-instance notification delivery
* Local session routing
* Horizontal gateway scalability

### Subscription Management

* Subscribe / unsubscribe APIs
* Topic-based notifications
* User-targeted notifications

### Observability

* Active WebSocket connections
* Delivery success/failure metrics
* Kafka consumption metrics
* Redis publish/consume metrics
* End-to-end delivery latency tracking

---

## 🚀 Running the Application

### Distributed Deployment

```bash
cd infrastructure
docker compose up --build
```

### Services

| Service        | URL                           |
| -------------- | ----------------------------- |
| Frontend       | http://localhost:5173         |
| Gateway        | http://localhost:8080         |
| Prometheus     | http://localhost:9090         |
| Kafka Exporter | http://localhost:9308/metrics |

---

## 💻 Local Development

### Start Infrastructure

```bash
cd infrastructure
docker compose up -d zookeeper kafka redis
```

### Start Backend

```bash
cd backend
mvn spring-boot:run
```

### Start Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

---

## 📡 API Examples

### Publish Direct Notification

```bash
curl -X POST http://localhost:8080/api/v1/notifications/publish \
-H "Content-Type: application/json" \
-d '{
  "targetUserId":"user-123",
  "topicKeys":[],
  "notificationType":"ORDER_UPDATE",
  "title":"Order Accepted",
  "body":"Order #456 is now accepted"
}'
```

### Subscribe to Topic

```bash
curl -X POST http://localhost:8080/api/v1/subscriptions/subscribe \
-H "Content-Type: application/json" \
-d '{
  "userId":"user-123",
  "topicKey":"stock:AAPL"
}'
```

### Publish Topic Notification

```bash
curl -X POST http://localhost:8080/api/v1/notifications/publish \
-H "Content-Type: application/json" \
-d '{
  "topicKeys":["stock:AAPL"],
  "notificationType":"PRICE_ALERT",
  "title":"AAPL Spike",
  "body":"AAPL crossed $250"
}'
```

---

## 🧪 Testing

### Direct User Notification

* Connect as `user-123`
* Publish direct notification
* Verify only `user-123` receives it

### Topic Broadcast

* Connect multiple users
* Subscribe to same topic
* Publish topic event
* Verify all subscribers receive notification

### Multi-Instance Delivery

* Run full Docker deployment
* Connect through load balancer
* Verify notifications are delivered regardless of consuming instance

### Observability Validation

Verify metrics through:

```text
http://localhost:8080/actuator/prometheus
```

and

```text
http://localhost:9090
```

---

## 📈 Scalability Considerations

* Kafka partitioning ensures per-user/topic ordering
* Redis Pub/Sub enables low-latency cross-instance delivery
* Sticky sessions supported through Nginx
* Bounded queues prevent slow-consumer bottlenecks
* Horizontal scaling supported through additional gateway instances

---

## 🔍 Interview Discussion Points

### Why Kafka and Redis together?

Kafka provides durable storage, replayability, and consumer scaling. Redis Pub/Sub provides low-latency fanout across gateway instances where active WebSocket sessions are connected.

### How is ordering guaranteed?

Notifications are partitioned by user/topic key, ensuring ordering within a partition.

### What is the main bottleneck?

WebSocket fanout and slow consumers at the gateway layer. This can be mitigated using bounded queues, adaptive dropping, and horizontal scaling.

### Future Improvements

* Persistent subscription storage using Redis Sets
* OpenTelemetry distributed tracing
* Reactive WebSocket pipeline
* Kubernetes deployment
* Authentication & authorization layer
* Notification persistence and replay support

---

## 📸 Screenshots

Add screenshots here after deployment:

* Notification Dashboard
* Topic Subscription Flow
* Real-Time Delivery Demo
* Prometheus Metrics Dashboard
* Docker Containers Running

---

## 👨‍💻 Author

Nikita Patil

Backend Developer | Java | Spring Boot | Kafka | Redis | Distributed Systems
