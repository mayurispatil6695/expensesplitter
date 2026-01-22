💸 ExpenseSplitter – Expense Tracking & Settlement Application

ExpenseSplitter is a backend-driven expense tracking and settlement application inspired by Splitwise.  
It is built using **Java and Spring Boot** and allows users to manage group expenses, split costs, and calculate settlements efficiently through REST APIs.

The project focuses on **backend architecture, RESTful API design, and database interaction**.

👨‍💻 Author : Mayuri Patil  
Backend Expense Management Application using Java & Spring Boot.

📄 License : This project is developed for learning and educational purposes.

---

🚀 Features

👤 User & Group Management
- Create users
- Create groups
- Add users to groups
- Manage group members

💰 Expense Management
- Add expenses within a group
- Split expenses among group members
- Support equal expense splitting
- Track individual contributions

🔁 Settlement Management
- Calculate who owes whom
- Generate settlement details
- Minimize number of transactions

🌐 REST API Based Architecture
- Clean controller-service-repository layering
- DTO-based request & response handling

---

🛠 Tech Stack

Component        Technology
Language         Java
Framework        Spring Boot
Architecture    REST APIs
ORM / Data       JPA / Hibernate
Database         SQL
Build Tool       Maven
Version Control  Git & GitHub

---

📁 Project Structure

expensesplitter/
│
├─ SplitExpense-java-backend/
│   ├─ src/main/java/com/example/splitwise/
│   │   ├─ config/         # Application configurations
│   │   ├─ controller/     # REST controllers
│   │   ├─ dto/            # Data Transfer Objects
│   │   ├─ model/          # Entity classes
│   │   ├─ repository/     # JPA repositories
│   │   ├─ service/        # Business logic
│   │   └─ SplitExpenseJavaBackendApplication.java
│   │
│   └─ src/main/resources/
│       └─ application.properties
│
├─ expenseshare-frontend/  # Frontend module (UI)
└─ README.md

---

🧩 Key Concepts Used

Spring Boot application layering  
RESTful API design  
DTO pattern  
Service-based business logic  
JPA & Hibernate ORM  
SQL database integration  
Maven project structure  

---

📡 Sample API Endpoints

| Method | Endpoint              | Description                  |
|-------|----------------------|------------------------------|
| POST  | /users               | Create new user              |
| POST  | /groups              | Create new group             |
| POST  | /expenses            | Add expense                  |
| GET   | /expenses/{groupId}  | View group expenses          |
| GET   | /settlements/{id}    | Calculate settlements        |

---

▶ How to Run the Backend

Option 1: Using IDE (Recommended)

1. Open project in IntelliJ / Eclipse / STS  
2. Update database configuration in `application.properties`  
3. Run `SplitExpenseJavaBackendApplication.java`  
4. Server starts on `http://localhost:8080`

Option 2: Using Terminal

```bash
mvn clean install
mvn spring-boot:run
