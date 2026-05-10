# E-Banking Backend

> A secure, AI-powered Digital Banking REST API built with Spring Boot 3.5, Spring Security JWT, and Spring AI.

**Author:** ELHAID Yousef  
**Institution:** ENSET Mohammedia  
**Academic Year:** 2025–2026

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Language |
| Spring Boot | 3.5.14 | Framework |
| Spring Security | 6.5 | Authentication & Authorization |
| Spring Data JPA | 3.5 | Database ORM |
| Spring AI | 1.0.0 | AI Chatbot |
| MySQL | 8.x | Database |
| JWT (jjwt) | 0.12.3 | Token-based auth |
| Telegram Bots | 6.9.7.1 | Telegram Bot integration |
| Lombok | 1.18 | Boilerplate reduction |
| Swagger/OpenAPI | 2.1.0 | API Documentation |
| Maven | 3.x | Build tool |

---

## Project Structure

```
src/main/java/ma/enset/ebanking_backend/
├── ai/
│   ├── AiConfig.java           # Spring AI + Telegram bot config
│   ├── BankingTools.java       # AI tools (@Tool methods)
│   ├── ChatBotService.java     # Chat logic with OpenAI
│   ├── ChatController.java     # POST /api/chat endpoint
│   └── TelegramBot.java        # Telegram Long Polling Bot
├── controller/
│   ├── AuthController.java     # POST /api/auth/login
│   ├── BankAccountRestAPI.java # Account operations endpoints
│   └── CustomerRestController.java # Customer CRUD endpoints
├── dto/
│   ├── AccountHistoryDTO.java
│   ├── AccountOperationDTO.java
│   ├── BankAccountDTO.java
│   ├── CurrentBankAccountDTO.java
│   ├── SavingBankAccountDTO.java
│   ├── CustomerDTO.java
│   ├── CreditDTO.java
│   ├── DebitDTO.java
│   └── TransferRequestDTO.java
├── entity/
│   ├── BankAccount.java        # Abstract (SINGLE_TABLE)
│   ├── CurrentAccount.java     # type = 'CA'
│   ├── SavingAccount.java      # type = 'SA'
│   ├── Customer.java
│   ├── AccountOperation.java
│   └── User.java               # App users with roles
├── enums/
│   ├── AccountStatus.java      # CREATED, ACTIVATED, SUSPENDED
│   └── OperationType.java      # DEBIT, CREDIT
├── exception/
│   ├── BankAccountNotFoundException.java
│   ├── BalanceNotSufficientException.java
│   ├── CustomerNotFoundException.java
│   └── GlobalExceptionHandler.java
├── mapper/
│   └── BankAccountMapper.java
├── repository/
│   ├── AccountOperationRepository.java
│   ├── BankAccountRepository.java
│   ├── CustomerRepository.java
│   └── UserRepository.java
├── security/
│   ├── JwtAuthFilter.java      # JWT request filter
│   ├── JwtService.java         # Token generation & validation
│   └── SecurityConfig.java     # Security rules + CORS
└── service/
    ├── BankAccountService.java  # Interface
    └── impl/
        └── BankAccountServiceImpl.java
```

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+
- MySQL (XAMPP recommended)
- OpenAI API Key
- Telegram Bot Token (from @BotFather)

### Setup

**1. Clone the repository**
```bash
git clone https://github.com/ELHAIDYousef/ebanking-backend.git
cd ebanking-backend
```

**2. Create `.env` file** in the project root:
```env
# Server
SERVER_PORT=8085

# Database
DB_URL=jdbc:mysql://localhost:3306/E-BANK?createDatabaseIfNotExist=true
DB_USERNAME=root
DB_PASSWORD=

# JPA
JPA_DDL_AUTO=update
JPA_SHOW_SQL=true

# JWT
JWT_SECRET=your_jwt_secret_here
JWT_EXPIRATION=86400000

# OpenAI
OPENAI_API_KEY=your_openai_api_key_here

# Telegram
TELEGRAM_BOT_TOKEN=your_telegram_bot_token_here
TELEGRAM_BOT_USERNAME=YourBotUsername
```

**3. Run the application**
```bash
mvn spring-boot:run
```

The server starts on `http://localhost:8085`

---

## API Endpoints

### Authentication
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Login and get JWT token |

### Customers
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/customers` | Authenticated | List all customers |
| GET | `/api/customers/search?keyword=` | Authenticated | Search customers |
| GET | `/api/customers/{id}` | Authenticated | Get customer by ID |
| GET | `/api/customers/{id}/accounts` | Authenticated | Get customer accounts |
| POST | `/api/customers` | ADMIN | Create customer |
| PUT | `/api/customers/{id}` | ADMIN | Update customer |
| DELETE | `/api/customers/{id}` | ADMIN | Delete customer |

### Bank Accounts
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/accounts` | Authenticated | List all accounts |
| GET | `/api/accounts/{id}` | Authenticated | Get account |
| GET | `/api/accounts/{id}/pageOperations` | Authenticated | Paginated operations |
| POST | `/api/accounts/current` | ADMIN | Create current account |
| POST | `/api/accounts/saving` | ADMIN | Create saving account |
| POST | `/api/accounts/debit` | Authenticated | Debit operation |
| POST | `/api/accounts/credit` | Authenticated | Credit operation |
| POST | `/api/accounts/transfer` | Authenticated | Transfer between accounts |

### AI Chat
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/chat` | Public | Chat with AI banking assistant |

---

## Security

The application uses **JWT (JSON Web Tokens)** for stateless authentication.

### Roles
| Role | Permissions |
|---|---|
| `ADMIN` | Full access — CRUD customers, create accounts, all operations |
| `USER` | Read access + debit/credit/transfer operations |

### Default Users (created on startup)
| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN, USER |
| `user` | `user123` | USER |

### Login Example
```bash
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "roles": ["ADMIN", "USER"]
}
```

Use the token in subsequent requests:
```bash
curl http://localhost:8085/api/customers \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

## AI Chatbot

The application integrates **Spring AI** with **OpenAI GPT-4o-mini** to provide an intelligent banking assistant.

### Available Tools (callable by AI)
- `getAllCustomers` — List all customers
- `searchCustomers` — Search by keyword
- `getCustomer` — Get customer by ID
- `getAllAccounts` — List all accounts
- `getAccount` — Get account by ID
- `getCustomerAccounts` — Get accounts for a customer
- `getAccountHistory` — Get paginated operation history
- `getTotalCustomers` — Count customers
- `getTotalAccounts` — Count accounts
- `getTotalBalance` — Sum of all balances

### Chat Endpoint
```bash
curl -X POST http://localhost:8085/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "How many customers do we have?"}'
```

### Telegram Bot
Search for `@EbankingBot` on Telegram and start chatting. The bot uses the same AI engine as the web chat.

---

## API Documentation

Swagger UI is available at:
```
http://localhost:8085/swagger-ui/index.html
```

---

## Database Schema

```
customer
├── id (PK)
├── name
└── email

bank_account (SINGLE_TABLE)
├── id (PK, UUID)
├── balance
├── created_at
├── status (CREATED/ACTIVATED/SUSPENDED)
├── currency
├── customer_id (FK)
├── type (CA/SA)
├── over_draft (CurrentAccount)
└── interest_rate (SavingAccount)

account_operation
├── id (PK)
├── operation_date
├── amount
├── type (DEBIT/CREDIT)
├── description
└── bank_account_id (FK)

users
├── id (PK)
├── username (unique)
├── password (BCrypt)
└── email

user_roles
├── user_id (FK)
└── roles
```

