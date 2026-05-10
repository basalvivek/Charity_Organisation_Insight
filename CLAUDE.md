# CLAUDE.md — Temple Trust Management System

## Project
Localhost desktop web app for charitable temple trust management.
**Stack:** Java 17 · Spring Boot · Spring Security · Spring Data JPA · Maven · Thymeleaf · Bootstrap 5 · PostgreSQL

---

## Architecture
```
src/main/java/com/temple/trust/
  ├── config/          # Security, app config
  ├── controller/      # @Controller classes
  ├── service/         # Business logic
  ├── repository/      # JPA repositories
  ├── entity/          # @Entity classes
  ├── dto/             # DTOs (only where needed)
  └── util/            # Shared utilities

src/main/resources/
  ├── templates/       # Thymeleaf HTML
  │   ├── layout/      # base layout (base.html)
  │   ├── auth/
  │   ├── member/
  │   ├── ec/
  │   ├── task/
  │   ├── fund/
  │   ├── expense/
  │   ├── purchase/
  │   ├── inventory/
  │   └── borrow/
  ├── static/
  │   ├── css/         # custom.css only
  │   └── js/          # minimal JS
  └── application.properties
```

---

## Module Build Order
| # | Module | Status |
|---|--------|--------|
| 1 | Authentication & Roles | ✅ Done |
| 2 | Member Management | ✅ Done |
| 3 | EC Management | ✅ Done |
| 4 | Task Management | ✅ Done |
| 5 | Fund Management | ✅ Done |
| 6 | Committed Fund Management | ✅ Done |
| 7 | Inventory Management | ✅ Done |
| 8 | Purchase Management | ✅ Done |
| 9 | Expense Management | ✅ Done |
| 10 | Borrow Management | ✅ Done |
| 11 | Email Reminder Scheduler | ⬜ Not Started |

Update status: ⬜ Not Started · 🔄 In Progress · ✅ Done

---

## Roles
`ADMIN` · `TRUSTEE` · `MEMBER` · `EC_MEMBER` · `VOLUNTEER`

---

## Core Database Tables
`users` · `roles` · `members` · `ec_members` · `tasks` · `task_assignments` · `task_progress` · `donations` · `fund_entries` · `committed_funds` · `expenses` · `purchases` · `inventory` · `borrowed_items` · `email_logs`

---

## Coding Rules for Claude

### Generate ONLY
- Files explicitly requested
- Incremental changes (not full file rewrites)
- Short inline comments where logic is non-obvious

### Never Generate
- Unchanged files
- Unit tests (unless asked)
- CI/CD config
- Docker/Kubernetes
- Multiple alternative implementations
- Verbose explanations of obvious code
- Sample/seed data (unless asked)

### Always
- Reuse `base.html` layout fragment
- Reuse existing service/repo if entity already exists
- Use pagination for all list views (`Pageable`)
- Use `@Slf4j` with INFO/ERROR only
- BCrypt for passwords
- CSRF enabled
- Validate inputs at controller level

### Never
- N+1 queries — use JOIN FETCH or projections
- Load full entity lists without pagination
- Duplicate entity/service/repository for same domain

---

## Shared Utilities (add here as created)
| Utility | Location | Purpose |
|---------|----------|---------|
| `EmailService` | `service/EmailService.java` | Async email via JavaMailSender + Thymeleaf template rendering |

---

## Existing Entities (add here as created)
| Entity | Table | Module |
|--------|-------|--------|
| `User` | `users` | Auth |
| `Role` | `roles` | Auth |
| `Member` | `members` | Member Mgmt — enums: MemberType (TRUSTEE,MEMBER,VOLUNTEER,EC_MEMBER), MemberStatus (ACTIVE,INACTIVE) |
| `EcMember` | `ec_members` | EC Mgmt — ManyToOne→Member, enum: EcStatus (ACTIVE,INACTIVE) |
| `Task` | `tasks` | Task Mgmt — enums: Priority (HIGH,MEDIUM,LOW), TaskStatus (PENDING,IN_PROGRESS,COMPLETED,CANCELLED) |
| `TaskAssignment` | `task_assignments` | ManyToOne→Task, ManyToOne→Member |
| `TaskProgress` | `task_progress` | ManyToOne→Task, progressPercent 0–100 |
| `Donation` | `donations` | ManyToOne→Member, BigDecimal amount, enum: PaymentMode (CASH,BANK_TRANSFER) |
| `FundEntry` | `fund_entries` | BigDecimal amount, enum: FundSource (PETTY_CASH,CASH_DEPOSIT,CARD_PAYMENT,EVENT_COLLECTION,MISCELLANEOUS) |
| `CommittedFund` | `committed_funds` | ManyToOne→Member(TRUSTEE), BigDecimal committedAmount, enum: CommitStatus (ACTIVE,COMPLETED,CANCELLED) |
| `CommittedFundPayment` | `committed_fund_payments` | ManyToOne→CommittedFund, BigDecimal amount, auto receipt CPT-YYYY-NNNN |
| `Inventory` | `inventory` | itemName, unit, totalQty, availableQty, damagedQty, lowStockThreshold, enums: ItemCategory, ItemStatus |
| `Purchase` | `purchases` | itemName, qty, unit, BigDecimal amount, vendor, date, ManyToOne→Inventory(optional), enum: PurchaseCategory |
| `Expense` | `expenses` | BigDecimal amount, vendor, date, billReference, enum: ExpenseCategory (ELECTRICITY,MAINTENANCE,SALARY,EVENT,FOOD,MISCELLANEOUS) |
| `Organisation` | `organisation` | Single record (id=1), orgName, shortName, logo(bytea), charity/VAT/Companies House/Gift Aid/Bank details. Injected as ${org} via @ControllerAdvice into ALL templates |
| `BorrowedItem` | `borrowed_items` | ManyToOne→Member, ManyToOne→Inventory(optional), itemName, qty, dates, enum: BorrowStatus (BORROWED,RETURNED,OVERDUE). Auto-restores inventory stock on return/delete |

## Thymeleaf Layout Pattern
Each page includes fragments from `layout/base.html`:
```html
<head th:replace="~{layout/base :: head('Page Title')}"></head>
<nav th:replace="~{layout/base :: navbar}"></nav>
<!-- page content -->
<div th:replace="~{layout/base :: scripts}"></div>
```

---

## application.properties (reference)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/temple_trust
spring.datasource.username=postgres
spring.datasource.password=<set by user>
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.thymeleaf.cache=false
server.port=8081
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
temple.mail.from=noreply@templetrust.org
```

---

## Before Starting Any Module
1. Check module status table above
2. Check Existing Entities table — reuse before creating
3. Check Shared Utilities table — reuse before creating
4. Only generate files for the requested module
