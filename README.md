# 💰 Personal Finance Tracker — REST API

A production-style **Spring Boot REST API** for tracking personal income and expenses,
setting monthly budgets per category, and generating financial summary reports.

Built with **Java 21**, **Spring Boot 3.3**, and **H2 file-based persistence**.  
Designed to be **resume-worthy** and fully explainable in a technical interview.

---

## 📋 Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [How to Run](#how-to-run)
- [API Endpoints](#api-endpoints)
- [Example Usage (cURL)](#example-usage-curl)
- [H2 Database Console](#h2-database-console)

---

## ✨ Features

| # | Feature | Description |
|---|---------|-------------|
| 1 | **Transaction CRUD** | Create, read, update, delete income & expense entries |
| 2 | **Smart Filtering** | Filter transactions by type, category, or date range |
| 3 | **Budget Management** | Set monthly spending limits per category |
| 4 | **Budget Alerts** | Real-time spend vs. limit tracking with exceeded flag |
| 5 | **Monthly Reports** | Summary with total income, expenses, savings rate, and category breakdown |
| 6 | **Input Validation** | All requests validated with descriptive error messages |
| 7 | **File Persistence** | Data survives app restarts via H2 file-based database |
| 8 | **Unit Tests** | Service layer tested with Mockito (no database required) |

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 (LTS) |
| Framework | Spring Boot 3.3 |
| Build Tool | Maven |
| Database | H2 (file-based, auto-schema) |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5 + Mockito + AssertJ |

---

## 📁 Project Structure

```
finance-tracker/
├── pom.xml                                          # Maven build & dependency config
├── README.md
│
└── src/
    ├── main/
    │   ├── java/com/financetracker/
    │   │   ├── FinanceTrackerApplication.java       # App entry point
    │   │   │
    │   │   ├── model/                               # Domain entities (DB tables)
    │   │   │   ├── Transaction.java                 # Core transaction entity
    │   │   │   ├── Budget.java                      # Monthly budget entity
    │   │   │   ├── TransactionType.java             # Enum: INCOME / EXPENSE
    │   │   │   └── Category.java                    # Enum: FOOD, SALARY, etc.
    │   │   │
    │   │   ├── dto/                                 # Data Transfer Objects (API shapes)
    │   │   │   ├── TransactionDTO.java
    │   │   │   ├── BudgetDTO.java
    │   │   │   └── MonthlySummaryDTO.java
    │   │   │
    │   │   ├── repository/                          # Data access layer (JPA)
    │   │   │   ├── TransactionRepository.java
    │   │   │   └── BudgetRepository.java
    │   │   │
    │   │   ├── service/                             # Business logic interfaces
    │   │   │   ├── TransactionService.java
    │   │   │   ├── BudgetService.java
    │   │   │   └── impl/                            # Concrete implementations
    │   │   │       ├── TransactionServiceImpl.java
    │   │   │       └── BudgetServiceImpl.java
    │   │   │
    │   │   ├── controller/                          # REST API endpoints
    │   │   │   ├── TransactionController.java
    │   │   │   └── BudgetController.java
    │   │   │
    │   │   └── exception/                           # Error handling
    │   │       ├── ResourceNotFoundException.java
    │   │       └── GlobalExceptionHandler.java
    │   │
    │   └── resources/
    │       ├── application.properties               # App & DB configuration
    │       └── data.sql                             # Seed data (10 sample transactions)
    │
    └── test/
        └── java/com/financetracker/
            └── TransactionServiceTest.java          # Unit tests
```

---

## 🚀 How to Run

### Prerequisites
- **Java 21+** — [Download here](https://adoptium.net/)
- **Maven 3.8+** — [Download here](https://maven.apache.org/download.cgi)

Verify installation:
```bash
java -version    # Should show: openjdk 21...
mvn -version     # Should show: Apache Maven 3.x...
```

### Steps

**1. Clone / Download the project**
```bash
cd finance-tracker
```

**2. Build the project**
```bash
mvn clean install
```

**3. Run the application**
```bash
mvn spring-boot:run
```

You should see:
```
========================================
  Personal Finance Tracker is running!
  API Base URL : http://localhost:8080/api
  H2 Console   : http://localhost:8080/h2-console
========================================
```

**4. Run unit tests**
```bash
mvn test
```

---

## 📡 API Endpoints

### Transactions — `/api/transactions`

| Method | URL | Description |
|--------|-----|-------------|
| `POST` | `/api/transactions` | Create a new transaction |
| `GET` | `/api/transactions` | Get all transactions |
| `GET` | `/api/transactions?type=EXPENSE` | Filter by type |
| `GET` | `/api/transactions?category=FOOD` | Filter by category |
| `GET` | `/api/transactions?startDate=2024-11-01&endDate=2024-11-30` | Filter by date range |
| `GET` | `/api/transactions/{id}` | Get single transaction |
| `PUT` | `/api/transactions/{id}` | Update a transaction |
| `DELETE` | `/api/transactions/{id}` | Delete a transaction |
| `GET` | `/api/transactions/summary?year=2024&month=11` | Monthly report |

### Budgets — `/api/budgets`

| Method | URL | Description |
|--------|-----|-------------|
| `POST` | `/api/budgets` | Set a monthly budget |
| `GET` | `/api/budgets` | Get all budgets with spend status |
| `GET` | `/api/budgets/category/{category}` | Get budget for one category |
| `PUT` | `/api/budgets/{id}` | Update budget limit |
| `DELETE` | `/api/budgets/{id}` | Delete a budget |

---

## 🧪 Example Usage (cURL)

### Create an expense
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Grocery Shopping",
    "amount": 1200.00,
    "type": "EXPENSE",
    "category": "FOOD",
    "note": "Weekly vegetables and fruits",
    "transactionDate": "2024-11-15"
  }'
```

### Create income
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "title": "November Salary",
    "amount": 85000.00,
    "type": "INCOME",
    "category": "SALARY",
    "transactionDate": "2024-11-01"
  }'
```

### Get all expenses
```bash
curl http://localhost:8080/api/transactions?type=EXPENSE
```

### Get monthly summary
```bash
curl "http://localhost:8080/api/transactions/summary?year=2024&month=11"
```

### Set a food budget
```bash
curl -X POST http://localhost:8080/api/budgets \
  -H "Content-Type: application/json" \
  -d '{ "category": "FOOD", "monthlyLimit": 5000.00 }'
```

### Check budget status for all categories
```bash
curl http://localhost:8080/api/budgets
```

### Error example — validation failure
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{ "title": "", "amount": -100, "type": "EXPENSE" }'
# Returns 400 Bad Request with fieldErrors
```

---

## 🗄 H2 Database Console

Access the built-in database UI at: **http://localhost:8080/h2-console**

Settings:
- **JDBC URL**: `jdbc:h2:file:./data/financedb`
- **Username**: `sa`
- **Password**: *(leave blank)*

Run SQL directly:
```sql
SELECT * FROM TRANSACTION ORDER BY TRANSACTION_DATE DESC;
SELECT * FROM BUDGET;
SELECT CATEGORY, SUM(AMOUNT) FROM TRANSACTION WHERE TYPE='EXPENSE' GROUP BY CATEGORY;
```

---

## 📊 Sample Data

On first startup, `data.sql` seeds:
- **5 budgets**: FOOD (₹5000), TRANSPORT (₹2000), SHOPPING (₹3000), UTILITIES (₹1500), HEALTHCARE (₹2000)
- **10 transactions** spread across the current month including salary, groceries, bills, freelance income, etc.

---

## 🔑 Valid Category Values

`SALARY` | `FREELANCE` | `INVESTMENT` | `OTHER_INCOME` |
`FOOD` | `TRANSPORT` | `SHOPPING` | `UTILITIES` |
`HEALTHCARE` | `EDUCATION` | `ENTERTAINMENT` | `RENT` | `OTHER_EXPENSE`

## 🔑 Valid Transaction Types

`INCOME` | `EXPENSE`
