# RateLimiter

# 🚦 Rate Limiter – Distributed System Design

This project demonstrates the **design and implementation of a Rate Limiter** for a **distributed system**.  
It focuses on **scalability, accuracy, and client transparency**, and includes a working implementation of the **Sliding Window Counter** algorithm.

---

## 📌 High-Level Design

<img width="848" height="587" alt="Rate Limiter Design" src="https://github.com/user-attachments/assets/eb3a5388-6822-4658-ad03-4bc7f886365b" />


> The diagram illustrates how requests flow through the rate limiter middleware, how rules are loaded, and how Redis is used for request counting.

---

## 🧩 System Flow (Client-Side Rate Limiter)

### 1️⃣ Rule Management
- Rate limiting rules are **stored on disk** (source of truth).
- Background **workers periodically pull rules from disk**.
- These rules are then **cached** to allow fast access by the rate limiter middleware.

---

### 2️⃣ Request Entry
- When a client sends a request, it **first reaches the Rate Limiter Middleware**.
- API servers are never hit directly without rate-limit validation.

---

### 3️⃣ Rate Limit Evaluation
The Rate Limiter Middleware:
- Loads **rate-limiting rules from cache**
- Fetches:
  - Request counters
  - Last request timestamp  
  from **Redis**

Based on this data, the middleware decides:

#### ✅ Allowed Request
- Request is forwarded to the **API servers**

#### ❌ Rate-Limited Request

- Middleware returns **HTTP 429 – Too Many Requests**
- The request is:
  - Either **dropped**
  - Or **pushed to a message queue** for async processing (optional)

---

## ⚙️ Rate Limiting Algorithms

Common algorithms used to implement rate limiting:

1. Token Bucket  
2. Leaky Bucket  
3. Fixed Window Counter  
4. Sliding Window Log  
5. **Sliding Window Counter** ✅

---

## 🧠 Implementation Choice

This project implements the **Sliding Window Counter** algorithm using a **Deque data structure** to improve accuracy while maintaining performance.

🔗 **Source Code**  
https://github.com/RutwijGhadge/RateLimiter

---

## 📣 Client Feedback via HTTP Headers

Clients should always be informed when throttling occurs.  
This is achieved using **HTTP response headers** along with `429 Too Many Requests`.

### Response Headers

- **X-RateLimit-Limit**  
  Maximum number of allowed requests within the time window

- **X-RateLimit-Remaining**  
  Remaining number of requests allowed

- **X-RateLimit-Retry-After**  
  Number of seconds to wait before retrying the request

---

## 🚀 Why Redis?

Rate limiting requires:
- Fast reads/writes
- Atomic operations
- Automatic expiration

Using a traditional database is inefficient due to **disk latency**.  
Redis is a perfect fit because it is **in-memory**, fast, and supports TTL.

### Redis Commands Used

- **INCR**  
  Atomically increments the request counter

- **EXPIRE**  
  Automatically removes the counter when the time window ends

---

## 🧾 Sample Rate Limiting Rule

```yaml
domain: messaging
descriptors:
  - key: message_type
    value: marketing
    rate_limit:
      unit: day
      requests_per_unit: 5
