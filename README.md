# QFlow — Smart Queue Management System

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Terminal UI](https://img.shields.io/badge/Terminal%20UI-256--Color%20ANSI-00d9ff?style=for-the-badge)
![Audio](https://img.shields.io/badge/Audio-8--Bit%20Chiptune-ff66b2?style=for-the-badge)

**QFlow** is a Java-based, MySQL-powered **Smart Queue Management System** featuring an interactive **256-color ANSI terminal frontend**, live **snowfall splash animation**, per-module color themes, and synthesized **8-bit Mario-style chiptune sound effects**.

It manages customers, services, service counters, priority tokens, live queues, background admin notifications, and multithreaded analytics reports from a clean console interface.

> **Exam & Teammate Prep:** See [docs/EXAM_AND_TEAM_GUIDE.md](docs/EXAM_AND_TEAM_GUIDE.md) for a complete end-to-end walkthrough, technical breakdown of the terminal UI & 8-bit sound synthesizer, and viva Q&A.

---

## Screenshots

### 1. Animated Snowfall Splash Screen & `[ENTER]` Launch
Displays an animated multi-layer snowfall sky around a shifting gradient **QFLOW** banner with an 8-bit opening fanfare before launching into the system.

<p align="center">
  <img src="docs/screenshots/splash-snowfall.png" alt="QFlow Snowfall Splash Screen" width="720" />
</p>

### 2. Admin Portal & Main Menu
Every module uses a dedicated color palette, gradient borders, rainbow dividers, colored option icons, and animated spinners/progress bars.

<table>
  <tr>
    <td align="center" width="50%">
      <strong>Admin Portal</strong><br/>
      <img src="docs/screenshots/admin-portal.png" alt="QFlow Admin Portal" width="100%" />
    </td>
    <td align="center" width="50%">
      <strong>Main Menu</strong><br/>
      <img src="docs/screenshots/main-menu.png" alt="QFlow Main Menu" width="100%" />
    </td>
  </tr>
</table>

### 3. Styled Token Slips, Live Counters & Reports
Status pills (`WAITING`, `SERVING`, `COMPLETED`, `CANCELLED`) and priority badges (`⚡ EMERGENCY`, `★ SENIOR`, `◆ NORMAL`) appear across token slips, queue views, and analytics cards.

<p align="center">
  <img src="docs/screenshots/cards-reports.png" alt="QFlow Token Slip, Now Serving, and Summary Report Cards" width="680" />
</p>

---

## Terminal UI & Audio Highlights

| Feature | Details |
| :--- | :--- |
| **Snowfall Splash Screen** | Live multi-layer falling snow (`*`, `✦`, `✧`, `•`, `·`, `°`) with wind drift around the **QFLOW** logo; press `[ENTER]` to play the launch progress bar and start. |
| **256-Color Module Themes** | Distinct color themes in `TerminalUI` for **Main**, **Admin**, **Customer**, **Service**, **Token**, **Queue**, **Reports**, and **Notifications**. |
| **8-Bit Chiptune Audio** | Pure-Java `javax.sound.sampled` NES-style pulse + triangle synthesizer in `SoundEffects`: opening fanfare, `[ENTER]` coin pickup, prompt tick, text/choice confirm blip, `1-UP` login chime, warning/error buzzes, and descending exit chime. |
| **Safe Input Parsing** | Numeric and text prompts handle invalid entries gracefully without `InputMismatchException` crashes. |
| **Environment Toggles** | Set `NO_COLOR=1` to disable ANSI colors or `QFLOW_MUTE=1` to mute sound effects. |

---

## Core Features

1. **Admin Access & Authentication**
   - Register new administrator accounts (PBKDF2-HMAC-SHA256 salted password hashes).
   - Authenticate admins before unlocking the main dashboard.
2. **Customer Management**
   - Add, view, search by ID, update, and delete customer records (respecting foreign-key constraints).
   - Bulk import customers from CSV with field validation and duplicate detection.
3. **Service Management**
   - Create, view, search, update, and delete offered services.
   - Configure descriptions, average service times (minutes), and active/inactive status.
4. **Token Management**
   - Issue daily sequential tokens (`token_number` + `issue_date` unique constraint) with priority levels: `NORMAL`, `SENIOR`, `EMERGENCY`.
   - Automatically calculate estimated wait time from service duration and active queue depth.
   - View all tokens, search by token ID or customer ID, update statuses, cancel `WAITING` tokens, and export to `qflow_tokens.csv`.
5. **Queue Management**
   - View the live `WAITING` queue ordered by priority (`EMERGENCY` → `SENIOR` → `NORMAL`) and arrival time.
   - Dispatch the next eligible token to an active idle counter, view `SERVING` tokens, and mark services `COMPLETED`.
6. **Reports & Analytics**
   - Token Summary, Service-wise Report, Daily Token Report, Average Service Time, Priority-wise Report, and Counter Performance Report.
   - Multithreaded parallel report generation (`ExecutorService`) with completion notifications.
7. **Admin Notifications & Live Monitor**
   - Background `NotificationMonitor` checks every minute for queue overload (`> 10` waiting tokens) and inactive counters.
   - View unread counts, inspect alert cards, and mark notifications as read.

---

## Technology Stack

| Technology | Usage |
| :--- | :--- |
| **Java 17+** | Core application logic, streams, concurrency, and `javax.sound.sampled` audio |
| **ANSI 256-Color + Unicode** | Rich terminal graphics, animations, cards, and status badges |
| **MySQL 8.x** | Persistent relational storage |
| **JDBC (`mysql-connector-j`)** | Java-to-MySQL database connectivity |
| **Apache Maven / `mvnw`** | Dependency management and build |
| **JUnit 5** | Unit testing (`src/test/java`) |

---

## Project Structure

```text
QFlow/
├── pom.xml
├── mvnw / mvnw.cmd
├── docs/
│   ├── screenshots/
│   │   ├── splash-snowfall.png
│   │   ├── admin-portal.png
│   │   ├── main-menu.png
│   │   └── cards-reports.png
│   ├── architecture.md
│   ├── database-design.md
│   ├── EXAM_AND_TEAM_GUIDE.md
│   ├── integration-contracts.md
│   └── requirements.md
├── sql/
│   ├── schema.sql
│   ├── sample_data.sql
│   └── queries.sql
├── exports/
└── src/
    ├── main/java/com/qflow/
    │   ├── admin/          # AdminDAO, AdminMenu
    │   ├── app/            # Main entrypoint & CustomerTest
    │   ├── customer/       # CustomerDAO, CustomerMenu
    │   ├── database/       # DatabaseConfig, DatabaseConnectionTest
    │   ├── enums/          # PriorityLevel, ServiceCategory, TokenStatus, UserRole
    │   ├── exception/      # QFlowException, ValidationException
    │   ├── model/          # Domain models, enums & DTOs
    │   ├── notifications/  # NotificationDAO, NotificationMenu, NotificationMonitor
    │   ├── queue/          # QueueDAO, QueueMenu, QueueManager, PriorityQueueManager
    │   ├── reports/        # ReportsDAO, ReportsMenu
    │   ├── repository/     # Repository interfaces
    │   ├── service/        # ServiceDAO, ServiceMenu, CustomerService, TokenService
    │   ├── streams/        # StreamDemo
    │   ├── token/          # TokenDAO, TokenMenu
    │   ├── ui/             # TerminalUI (colors/snowfall/cards) & SoundEffects (8-bit synth)
    │   └── util/           # InputValidator, TokenGenerator
    └── test/java/com/qflow/
```

---

## Database Design

| Table | Purpose |
| :--- | :--- |
| `Customer` | Stores customer profiles (`customer_id`, `name`, `phone`, `email`) |
| `Service` | Stores offered services, descriptions, average durations, and active status |
| `Counter` | Maps service counters to services and active availability |
| `Token` | Tracks issued tokens, priority (`NORMAL`, `SENIOR`, `EMERGENCY`), status (`WAITING`, `SERVING`, `COMPLETED`, `CANCELLED`), and estimated wait time |
| `ServiceHistory` | Records start/completion timestamps, service duration, and remarks |
| `Admin` | Stores administrator/staff credentials and roles |
| `AdminNotification` | Stores system alerts (`WARNING`, `ALERT`, `SUCCESS`) and read state |

---

## Setup & Running

### Prerequisites
- **JDK 17+** (tested with Temurin JDK 25 targeting `--release 17`)
- **MySQL Server 8.x**
- **Apache Maven** or included `./mvnw` wrapper

### 1. Clone the repository
```bash
git clone https://github.com/goutamsetia/QFlow.git
cd QFlow
```

### 2. Create and initialize the database
```sql
CREATE DATABASE qflow;
USE qflow;
```
Load the schema and optional sample data:
```bash
mysql -u root -p qflow < sql/schema.sql
mysql -u root -p qflow < sql/sample_data.sql
```

### 3. Configure database credentials
Update `src/main/java/com/qflow/database/DatabaseConfig.java` to match your local MySQL settings:
```java
public static final String URL = "jdbc:mysql://127.0.0.1:3306/qflow";
public static final String USERNAME = "root";
public static final String PASSWORD = "your_mysql_password";
```
> **Note:** Do not commit real credentials to a public repository.

### 4. Compile & Run
Using `javac` directly (UI preview without extra Maven plugins):
```bash
mkdir -p target/classes
javac --release 17 -d target/classes $(find src/main/java -name "*.java")
java -cp "target/classes:path/to/mysql-connector-j.jar" com.qflow.app.Main
```
Or run `com.qflow.app.Main` directly from IntelliJ IDEA / VS Code after importing `pom.xml` so `mysql-connector-j` is on the runtime classpath.

### Optional Flags
```bash
QFLOW_MUTE=1 java -cp ... com.qflow.app.Main   # Disable 8-bit sound effects
NO_COLOR=1   java -cp ... com.qflow.app.Main   # Disable ANSI colors
```

---

## License & Credits

Built for smart queue management with Java, MySQL, 256-color ANSI terminal graphics, and synthesized 8-bit audio.  
**QFlow — Manage queues smarter.**
