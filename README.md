# 🚦 API Rate Limiter

<div align="center">

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.5-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=for-the-badge&logo=lombok&logoColor=white)
![Status](https://img.shields.io/badge/Status-Active-brightgreen?style=for-the-badge)

**A robust, in-memory API Rate Limiter built with Spring Boot — featuring a real-time interactive dashboard to visualize and test rate limiting algorithms.**

[Features](#-features) • [Algorithms](#-supported-algorithms) • [Getting Started](#-getting-started) • [API Reference](#-api-reference) • [Dashboard](#️-dashboard) • [Future Enhancements](#-future-enhancements)

</div>

---

## 📖 Overview

**ApiRateLimiter** is a Spring Boot application that demonstrates multiple rate limiting strategies commonly used in production systems. It exposes configurable REST endpoints that enforce request quotas per client/IP, and ships with an interactive HTML/CSS/JS dashboard for real-time visualization and testing.

Whether you're learning system design concepts or need a reference implementation, this project covers the core algorithms with clean, extensible Java code.

---

## ✨ Features

- ✅ **Multiple Rate Limiting Algorithms** — Token Bucket, Sliding Window Log, Fixed Window Counter, Leaky Bucket
- ✅ **Interactive Dashboard** — Real-time frontend UI to send requests and see rate limiting in action
- ✅ **Per-Client Limiting** — Tracks limits based on IP address or custom client identifier
- ✅ **Configurable Limits** — Easily tune request counts and time windows per algorithm
- ✅ **HTTP 429 Responses** — Returns proper `Too Many Requests` status with retry information
- ✅ **Spring Boot 4.x** — Built on the latest Spring Boot framework with Java 25
- ✅ **Lombok** — Cleaner, boilerplate-free code

---

## 🧠 Supported Algorithms

### 1. 🪣 Token Bucket
Tokens are added to a bucket at a fixed rate. Each request consumes one token. If the bucket is empty, the request is rejected.

```
Allows burst traffic while maintaining a steady average rate.
```

### 2. 🪟 Fixed Window Counter
Counts requests within a fixed time window (e.g., 100 requests per minute). The counter resets at the start of each new window.

```
Simple and memory-efficient, but vulnerable to boundary bursts.
```

### 3. 📜 Sliding Window Log
Stores a timestamp log of each request. At any point, only requests within the last N seconds are counted.

```
Most accurate — no boundary burst issues. Higher memory usage.
```

### 4. 💧 Leaky Bucket
Requests are added to a queue (bucket) and processed at a fixed rate. Excess requests overflow and are dropped.

```
Enforces a strict output rate — smooths out burst traffic.
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 25 |
| Framework | Spring Boot 4.0.5 |
| Build Tool | Maven (mvnw) |
| Code Generation | Lombok |
| Frontend | HTML5 / CSS3 / Vanilla JS |
| Storage | In-Memory (ConcurrentHashMap) |

---

## 🚀 Getting Started

### Prerequisites

- Java 25+
- Maven 3.9+ (or use the included `mvnw` wrapper)

### Clone the Repository

```bash
git clone https://github.com/neeraj2710/ApiRateLimiter.git
cd ApiRateLimiter
```

### Build & Run

```bash
# Using Maven Wrapper (recommended)
./mvnw spring-boot:run

# OR on Windows
mvnw.cmd spring-boot:run
```

The application will start on **`http://localhost:8080`**

### Run Tests

```bash
./mvnw test
```

---

## 📡 API Reference

All endpoints return `200 OK` on success and `429 Too Many Requests` when the rate limit is exceeded.

### Common Response Headers

| Header | Description |
|--------|------------|
| `X-RateLimit-Limit` | Max requests allowed |
| `X-RateLimit-Remaining` | Remaining requests in current window |
| `X-RateLimit-Reset` | Timestamp when the limit resets |
| `Retry-After` | Seconds to wait before retrying (on 429) |

### Endpoints

```http
GET /api/token-bucket
GET /api/fixed-window
GET /api/sliding-window
GET /api/leaky-bucket
```

### Example Response — Success

```json
{
  "status": "success",
  "message": "Request processed successfully",
  "algorithm": "Token Bucket",
  "remainingTokens": 8
}
```

### Example Response — Rate Limited (429)

```json
{
  "status": "error",
  "message": "Too Many Requests",
  "retryAfter": 15
}
```

---

## 🖥️ Dashboard

Open your browser at **`http://localhost:8080`** to access the interactive dashboard.

The dashboard allows you to:

- Select a rate limiting algorithm
- Fire single or burst requests with one click
- See real-time accept/reject counters and visual indicators
- Observe how each algorithm behaves differently under load

---

## 📁 Project Structure

```
ApiRateLimiter/
├── src/
│   ├── main/
│   │   ├── java/com/mardox/bloghub/APIRateLimiterTest/
│   │   │   ├── APIRateLimiterTestApplication.java   # Spring Boot entry point
│   │   │   ├── controller/                          # REST controllers
│   │   │   ├── service/                             # Rate limiter logic
│   │   │   └── model/                               # Request/Response models
│   │   └── resources/
│   │       ├── static/                              # Frontend (HTML/CSS/JS)
│   │       └── application.properties               # App configuration
│   └── test/                                        # Unit tests
├── .mvn/wrapper/                                    # Maven wrapper
├── pom.xml                                          # Project dependencies
└── README.md
```

---

## ⚙️ Configuration

Customize rate limits in `src/main/resources/application.properties`:

```properties
# Token Bucket
rate-limiter.token-bucket.capacity=10
rate-limiter.token-bucket.refill-rate=1

# Fixed Window
rate-limiter.fixed-window.limit=10
rate-limiter.fixed-window.duration-seconds=60

# Sliding Window
rate-limiter.sliding-window.limit=10
rate-limiter.sliding-window.duration-seconds=60

# Leaky Bucket
rate-limiter.leaky-bucket.capacity=10
rate-limiter.leaky-bucket.leak-rate=1
```

---

## 🔮 Future Enhancements

### 🏗️ Infrastructure & Scalability
- [ ] **Redis Integration** — Replace in-memory storage with Redis for distributed, multi-instance deployments
- [ ] **Database Persistence** — Log rate limit events to a database for auditing and analytics
- [ ] **Docker Support** — Add `Dockerfile` and `docker-compose.yml` for containerized deployment

### 🧩 New Algorithms
- [ ] **Sliding Window Counter** — Hybrid of Fixed Window and Sliding Log for memory-efficient accuracy
- [ ] **Concurrent Request Limiter** — Limit the number of simultaneous in-flight requests per client
- [ ] **Adaptive Rate Limiting** — Dynamically adjust limits based on server load and system health

### 🔐 Security & Auth
- [ ] **API Key Authentication** — Rate limit per API key instead of just IP
- [ ] **JWT-based Client Identification** — Tie rate limits to authenticated user identity
- [ ] **IP Whitelist/Blacklist** — Allow bypass or permanent block for specific IPs
- [ ] **Spring Security Integration** — Secure the admin dashboard and configuration endpoints

### 📊 Observability
- [ ] **Actuator + Micrometer Metrics** — Expose rate limit counters to Prometheus/Grafana
- [ ] **Structured Logging** — JSON logs with request metadata for centralized log analysis (ELK stack)
- [ ] **Alerting** — Trigger alerts when a client consistently hits rate limits

### 🎛️ Configuration & Operations
- [ ] **Hot-Reload Config** — Change rate limits at runtime via an admin API without restarting
- [ ] **Per-Route Limits** — Apply different rate limits to different endpoints independently
- [ ] **Tiered Rate Limiting** — Different limits for Free, Pro, and Enterprise client tiers
- [ ] **Graceful Degradation** — Queue requests instead of rejecting during temporary spikes

### 🧪 Testing
- [ ] **Load Testing Suite** — Integrate JMeter or Gatling scripts to benchmark each algorithm
- [ ] **Chaos Testing** — Test behavior under Redis failures or high-concurrency edge cases

---

## 🤝 Contributing

Contributions are welcome! Here's how:

1. **Fork** the repository
2. **Create** a feature branch: `git checkout -b feature/your-feature-name`
3. **Commit** your changes: `git commit -m 'Add some feature'`
4. **Push** to the branch: `git push origin feature/your-feature-name`
5. **Open** a Pull Request

Please ensure your code follows existing conventions and includes tests where applicable.

---

## 📄 License

This project is currently **unlicensed**. If you'd like to use or contribute, please contact the author directly.

> 💡 **Tip:** Add a `LICENSE` file to your repo via GitHub's **Add file** button. MIT License is recommended for open-source Java projects.

---

## 👤 Author

**Neeraj** — [@neeraj2710](https://github.com/neeraj2710)

---

<div align="center">

If you found this helpful, please consider giving it a ⭐ — it means a lot!

</div>
