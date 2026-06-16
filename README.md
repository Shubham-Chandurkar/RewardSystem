# 🎯 Reward Calculator API

A Spring Boot REST API that calculates customer reward points based on transaction amounts.  
This project demonstrates clean architecture, async processing, and robust error handling — perfect for learning and sharing with others.

---

## ✨ Features
- 🔹 Multi-customer reward aggregation
- 🔹 Time-frame filtering (configurable months)
- 🔹 Asynchronous processing with `CompletableFuture`
- 🔹 Detailed customer metrics (average spend, highest reward month)
- 🔹 Input validation and custom exceptions
- 🔹 Global exception handling with consistent JSON responses
- 🔹 Structured logging using SLF4J + Logback
- 🔹 JUnit 5 test coverage for multiple scenarios

---

## 🛠️ Technology Stack
- Spring Boot 3.x+
- Java 17
- Maven 3.8+
- JUnit 5
- Jakarta Bean Validation
- SLF4J + Logback

---

## 📂 Project Structure
- `RetailerRewardsApplication.java` → Main entry point
- `RewardsController.java` → REST endpoints
- `RewardService.java` / `RewardServiceImpl.java` → Service layer
- `Transaction.java` → Model
- `RewardSummary.java` / `CustomerRewardDetailsDTO.java` → DTOs
- `InvalidTransactionException.java`, `CustomerNotFoundException.java`, `InvalidTimeFrameException.java` → Custom exceptions
- `GlobalExceptionHandler.java` → Centralized error handling
- `RewardServiceImplTest.java` → Unit tests

---

## 🚀 API Endpoints

### 1. Health Check
**GET** `/rewards/health`  
Response:
```json
Reward Calculator API is running
```

---

### 2. Aggregate Rewards
**POST** `/rewards/aggregate`  
Request:
```json
[
  { "customerId": "CUST001", "customerName": "Alice", "amount": 120, "date": "2026-03-10" },
  { "customerId": "CUST002", "customerName": "Bob", "amount": 200, "date": "2026-03-15" }
]
```

Response:
```json
{
  "CUST001": { "monthlyPoints": { "2026-03": 90 }, "totalPoints": 90 },
  "CUST002": { "monthlyPoints": { "2026-03": 250 }, "totalPoints": 250 }
}
```

---

### 3. Customer Rewards (Timeframe)
**POST** `/rewards/customer/{customerId}?months=N`  
Request:
```json
[
  { "customerId": "CUST001", "customerName": "Alice", "amount": 120, "date": "2026-03-10" },
  { "customerId": "CUST001", "customerName": "Alice", "amount": 75, "date": "2026-04-05" }
]
```

Response:
```json
{
  "customerId": "CUST001",
  "customerName": "Alice",
  "totalTransactions": 2,
  "totalSpending": 195.0,
  "monthlyPoints": { "2026-03": 90, "2026-04": 25 },
  "totalPoints": 115,
  "avgTransactionAmount": 97.5,
  "highestRewardMonth": "2026-03"
}
```

---

## 🧮 Reward Calculation Logic
- $0–50 → 0 points  
- $50–100 → 1 point per dollar over 50  
- $100+ → 2 points per dollar over 100 + 50 points  

Examples:  
- $75 → 25 points  
- $120 → 90 points  
- $150 → 150 points  

---

## ⚠️ Error Handling
- `InvalidTransactionException (400)` → Missing/invalid transaction data  
- `CustomerNotFoundException (404)` → Customer not found  
- `InvalidTimeFrameException (400)` → Invalid months parameter  

Error Response Example:
```json
{
  "timestamp": "2026-06-15T22:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Customer ID cannot be blank"
}
```

---

## 🛠️ Setup & Installation
Prerequisites:
- Java 17+
- Maven 3.8+

Steps:
```bash
git clone https://github.com/Shubham-Chandurkar/RewardSystem.git
cd RewardSystem
mvn clean install
mvn spring-boot:run
```

---

## ✅ Testing
Run all tests:
```bash
mvn test
```

Covers:
- Points calculation
- Aggregation
- Customer timeframe filtering
- Exception handling

---

## 🔧 Troubleshooting
- Ensure port 8080 is free  
- Verify Java and Maven installation  
- Run `mvn clean install` if dependencies fail  

---

## 📌 Support
For issues or questions, please contact the development team or create an issue in the repository.

---

**Last Updated**: June 16, 2026  
**Version**: 1.0.0
