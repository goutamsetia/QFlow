# QFlow — Exam Preparation & Teammate Walkthrough Guide

This guide explains **what QFlow does**, **how every layer works**, **how the animated colored terminal UI and 8-bit Mario-style sound effects were built**, and **key exam/viva questions with model answers** so you and your teammates can explain the whole project clearly.

---

## 1. 30-Second Elevator Pitch (For Viva / Demo Intro)

> **QFlow** is a Java 17 + MySQL **Smart Queue Management System** built with JDBC, Maven, multithreading, Java Streams, PBKDF2 password hashing, a 256-color ANSI animated terminal UI, and pure-Java `javax.sound.sampled` 8-bit audio synthesis. It manages **Admins, Customers, Services, Priority Tokens (`EMERGENCY` > `SENIOR` > `NORMAL`), Counters, Live Queues, Background Alerts, and Parallel Analytics Reports**.

---

## 2. How the Project Works End-to-End (Runtime Flow)

```text
User runs com.qflow.app.Main
        │
        ▼
[1] TerminalUI.showSplashScreen(sc)
    ├── Plays 8-bit Mario opening fanfare asynchronously (SoundEffects.playStartupChime)
    ├── Animates multi-layer snowfall around the glowing QFLOW logo (~10.5 FPS)
    └── Waits for [ENTER] ──▶ plays Coin pickup chime + rainbow progress bar
        │
        ▼
[2] AdminMenu.showMenu(sc)  (Theme.ADMIN)
    ├── [1] Register New Admin ──▶ AdminDAO.registerAdmin() (PBKDF2WithHmacSHA256 + 16-byte salt)
    ├── [2] Admin Login        ──▶ AdminDAO.loginAdmin() (verifies hash) + 1-UP chime on success
    └── [0] Exit               ──▶ TerminalUI.printGoodbye() + descending exit chime
        │
        ▼ (after login succeeds)
[3] NotificationMonitor.startMonitoring()
    └── ScheduledExecutorService checks every 1 minute for:
        • > 10 WAITING tokens  ──▶ "Queue Overload Alert" (WARNING)
        • Inactive counters    ──▶ "Inactive Counter Alert" (ALERT)
        (deduplicates within 30 minutes)
        │
        ▼
[4] Main Menu Loop (Theme.MAIN)
    ├── [1] CustomerMenu      ──▶ CustomerDAO (CRUD + CSV import)
    ├── [2] ServiceMenu       ──▶ ServiceDAO (CRUD + avg wait time + active flag)
    ├── [3] TokenMenu         ──▶ TokenDAO (generate, search, status, cancel, CSV export)
    ├── [4] QueueMenu         ──▶ QueueDAO (view waiting, call next, view serving, complete)
    ├── [5] ReportsMenu       ──▶ ReportsDAO (6 reports + parallel ExecutorService runner)
    ├── [6] NotificationMenu  ──▶ NotificationDAO (view alerts, unread count, mark as read)
    └── [0] Exit Application  ──▶ stops NotificationMonitor, closes Scanner, plays exit chime
```

---

## 3. Package & Module Map (Who Owns What)

| Package | Key Classes | Responsibility |
| :--- | :--- | :--- |
| `com.qflow.app` | `Main`, `CustomerTest` | Application entry point, startup splash, main menu loop |
| `com.qflow.ui` | `TerminalUI`, `SoundEffects` | 256-color ANSI styling, snowfall splash, safe input, 8-bit chiptune synth |
| `com.qflow.admin` | `AdminMenu`, `AdminDAO` | Admin registration & login with salted PBKDF2 password hashing |
| `com.qflow.customer` | `CustomerMenu`, `CustomerDAO` | Customer CRUD + validated CSV bulk import |
| `com.qflow.service` | `ServiceMenu`, `ServiceDAO`, `CustomerServiceImpl`, `TokenServiceImpl` | Service CRUD + service-layer implementations tested by JUnit |
| `com.qflow.token` | `TokenMenu`, `TokenDAO` | Daily token numbering, wait-time calculation, status updates, CSV export |
| `com.qflow.queue` | `QueueMenu`, `QueueDAO`, `PriorityQueueManager`, `QueueManager` | Priority queue ordering (`EMERGENCY`, `SENIOR`, `NORMAL`) & counter dispatch |
| `com.qflow.reports` | `ReportsMenu`, `ReportsDAO` | Token, service, daily, average-time, priority, counter & parallel reports |
| `com.qflow.notifications` | `NotificationMenu`, `NotificationDAO`, `NotificationMonitor` | Background 1-minute scheduler & admin notification inbox |
| `com.qflow.database` | `DatabaseConfig`, `DatabaseConnectionTest` | MySQL JDBC connection URL (`jdbc:mysql://127.0.0.1:3306/qflow`), user & password |
| `com.qflow.model` / `enums` | `Customer`, `Token`, `ServiceCategory`, `Priority`, `TokenStatus`, DTOs | Domain models, enums, and Data Transfer Objects |
| `com.qflow.repository` / `util` / `exception` | `*Repository`, `InputValidator`, `TokenGenerator`, `QFlowException` | Repository contracts, input validation, token formatting, custom exceptions |

---

## 4. "How Did This Happen?" — Explaining the New Terminal UI & Sound Upgrades

If a teammate or examiner asks **"How did you make a Java console app have colors, falling snow, and Mario sounds without external libraries?"**, here is the exact technical explanation:

### A. Replacing Plain Black-and-White with 256-Color ANSI UI (`TerminalUI.java`)
1. **ANSI Escape Sequences**:
   - Standard terminals (macOS Terminal, iTerm2, VS Code, Linux, Windows Terminal) interpret ANSI escape codes such as:
     - `\u001B[38;5;<N>m` → 256-color foreground (text/border color)
     - `\u001B[48;5;<N>m` → 256-color background (used for pill badges like `WAITING`, `SERVING`, `EMERGENCY`, `SENIOR`, `NORMAL`)
     - `\u001B[1m` → Bold, `\u001B[0m` → Reset
   - Setting `NO_COLOR` in the environment disables all escape codes cleanly (`COLOR_ENABLED = System.getenv("NO_COLOR") == null`).
2. **Per-Module Color Themes (`TerminalUI.Theme` enum)**:
   - Each module passes its own theme (`MAIN`, `ADMIN`, `CUSTOMER`, `SERVICE`, `TOKEN`, `QUEUE`, `REPORTS`, `NOTIFICATIONS`) to `printHeader`, `printSection`, and `printCardHeader`, giving every screen a distinct color identity.
3. **Unicode Box-Drawing Alignment**:
   - Uses single-column BMP box characters (`╔`, `═`, `╗`, `║`, `╚`, `╝`, `┌`, `─`, `┐`, `│`, `└`, `┘`, `◆`, `◈`, `★`, `✦`) instead of variable-width emojis so box borders stay aligned.
   - `centerColoredLine` strips ANSI codes via regex (`\u001B\[[;\d]*m`) before computing visible character padding.
4. **Crash-Proof Input Handling (`readInt` / `readLine`)**:
   - Replaced raw `Scanner.nextInt()` calls (which throw `InputMismatchException` on non-numeric input and leave trailing `\n` characters in the buffer) with `sc.nextLine().trim()` + `Integer.parseInt(...)` inside a retry loop.

### B. How the Animated Snowfall Splash Screen Works (`TerminalUI.showSplashScreen`)
1. **Two-Thread Coordination**:
   - A **daemon listener thread** (`qflow-splash-input`) waits on `sc.nextLine()` and flips an `AtomicBoolean enterPressed` flag to `true` as soon as the user hits `[ENTER]`.
   - Meanwhile, the **main thread** runs the animation loop at ~10.5 FPS (`Thread.sleep(95)`).
2. **Zero-Flicker Frame Rendering**:
   - Clears the screen once (`\u001B[H\u001B[2J`), hides the cursor (`\u001B[?25l`), and on every tick builds the entire `21 × 70` character + color grid into a single `StringBuilder` prefixed with `\u001B[H` (move cursor to top-left) and flushes once—avoiding full-screen clear flicker.
   - A `finally` block always restores the cursor (`\u001B[?25h`).
3. **Particle Motion & Card Composite**:
   - 34 snowflake particles (`*`, `✦`, `✧`, `•`, `·`, `°`) fall at randomized speeds (`0.35–0.90` rows/tick) with sinusoidal horizontal wind sway (`Math.sin(tick * 0.22 + phase) * 1.4`).
   - The center `56 × 14` **QFLOW** card is drawn on top of the particle grid with a rotating aurora-gradient border (`aurora[(tick + offset) % aurora.length]`).
4. **Launch Transition**:
   - Once `[ENTER]` is pressed, `showProgressBar("Launching QFlow System", 360)` renders a 24-block rainbow progress bar (`█` / `░`) before opening `AdminMenu`.

### C. How the 8-Bit Mario-Style Sound Synthesizer Works (`SoundEffects.java`)
Zero `.wav` or `.mp3` files are needed—all audio is **mathematically synthesized in real time** using the standard JDK `javax.sound.sampled` API (`AudioFormat` at `44,100 Hz`, `16-bit signed mono PCM`, streamed to a `SourceDataLine`):

1. **Waveforms (Classic NES Sound Channels)**:
   - **Lead Channel (`pulseWave`)**: 25%-duty square/pulse wave (`(t * freq) % 1.0 < 0.25 ? 1.0 : -1.0`) gives that bright, punchy 8-bit chiptune timbre.
   - **Bass Channel (`triangleWave`)**: Triangle wave (`4.0 * Math.abs(phase - 0.5) - 1.0`) gives warm retro sub-bass on the opening fanfare.
   - **Envelope Shaping**: Each note applies a `3–4 ms` fade-in/out edge ramp plus exponential decay (`Math.exp(-2.2 * i / noteSamples)`) to prevent speaker clicks.
2. **Sound Event Mapping**:
   - **Opening Splash** (`playStartupChime`): Bouncy 7-note 8-bit melody (`E5 E5 · E5 · C5 E5 G5 · G4`) + triangle bass.
   - **Press `[ENTER]`** (`playLaunchChime`): Classic Coin pickup (`B5 → E6`, `987.77 Hz → 1318.51 Hz`).
   - **Prompt Appears** (`playPromptTick`): Short 25 ms dialog tick (`A5`, `880 Hz`).
   - **Text / Choice Entered** (`playInputConfirm`): Punchy 2-note blip (`G5 → C6`).
   - **Admin Login Success** (`playSuccessChime`): Fast 6-note 1-UP arpeggio (`E5 → G5 → E6 → C6 → D6 → G6`).
   - **Standard Success / Warning / Error**: Coin blip (`playCoinBlip`), double alert (`playWarningBlip`), low bonk (`playErrorBuzz`: `G3 → D3`).
   - **Exit** (`playGoodbyeChime`): Descending 4-note farewell chime (`G5 → E5 → C5 → G4`, played synchronously so the JVM does not exit mid-note).
3. **Instant Interruption (`SOUND_SEQ` + `stopActiveLine`)**:
   - An `AtomicLong SOUND_SEQ` counter and `stopActiveLine()` ensure that if the user presses `[ENTER]` while the opening melody is still playing, the previous `SourceDataLine` stops cleanly and the new sound plays immediately with zero overlap or lag.
   - Setting `QFLOW_MUTE=1` (or `true`) mutes all sounds, and headless environments without audio hardware fail gracefully (`catch (Throwable ignored)`).

---

## 5. Key Core Logic & Database Concepts (High-Yield Exam Topics)

### 1. Password Hashing (`AdminDAO.java`)
- **Algorithm**: `PBKDF2WithHmacSHA256` via `SecretKeyFactory`.
- **Salt**: 16 random bytes generated per user with `SecureRandom`, Base64-encoded.
- **Work Factor / Key Size**: `65,536` iterations, `256`-bit derived key.
- **Storage Format**: `salt:hash` stored in `Admin.password_hash`. On login, the salt is extracted, the entered password is hashed with the same salt, and hashes are compared.

### 2. Token Generation & Estimated Wait Time (`TokenDAO.java`)
- **Daily Sequence**: `SELECT COALESCE(MAX(token_number), 0) + 1 FROM Token WHERE issue_date = CURDATE()` — resets token numbering per day, enforced by `UNIQUE (token_number, issue_date)` in SQL.
- **Wait Time Formula**:
  $$\text{estimated\_wait\_time} = \text{service.average\_time} \times (\text{count of WAITING or SERVING tokens for that service})$$
- **Cancellation Rule**: `cancelToken` only cancels tokens currently in `WAITING` status (`WHERE token_id = ? AND status = 'WAITING'`).

### 3. Priority Queue Dispatch (`QueueDAO.java`)
- Tokens are ordered using SQL `CASE` priority ranking + FIFO tie-breaking on `created_at`:
  ```sql
  ORDER BY
    CASE t.priority
      WHEN 'EMERGENCY' THEN 1
      WHEN 'SENIOR'    THEN 2
      WHEN 'NORMAL'    THEN 3
    END, t.created_at ASC
  ```
- Before calling the next token (`callNextToken(counterId)`), `QueueDAO` checks that the counter is not already `SERVING` another customer and filters by `co.counter_id = ? AND co.is_active = 1`.

### 4. Multithreading & Java Streams (`ReportsDAO.java`, `NotificationMonitor.java`)
- **Parallel Reports (`ReportsDAO.generateAllReportsParallel`)**:
  - Uses `Executors.newFixedThreadPool(3)` to run `getTokenSummary()`, `getServiceWiseReport()`, and `getCounterPerformanceReport()` concurrently via `Future<?>`, shuts down the executor, waits with `Future.get()` on a monitor thread, and logs a `"SUCCESS"` notification to `AdminNotification`.
- **Background Monitoring (`NotificationMonitor`)**:
  - Uses `Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(..., 0, 1, TimeUnit.MINUTES)` and shuts down cleanly on application exit (`stopMonitoring()`).
- **Java Streams (`ReportsDAO.getServiceWiseReport`, `QueueDAO.viewCurrentQueue`)**:
  - Demonstrates `stream()`, `filter()`, `distinct()`, `sorted(Comparator...)`, `skip()`, `limit()`, and `forEach()`.

### 5. JDBC Best Practices Across DAOs
- All database queries use `PreparedStatement` with `?` parameter placeholders to prevent SQL injection.
- Connections, statements, and result sets are managed with `try-with-resources` (`AutoCloseable`) so resources never leak.
- Foreign-key delete violations (`SQLException` error code `1451`) and duplicate CSV imports (error code `1062`) are caught and translated into user-friendly error messages.

---

## 6. Viva / Exam Practice Q&A

1. **Q: Why use `PreparedStatement` instead of `Statement` with string concatenation?**  
   **A:** `PreparedStatement` precompiles the SQL template and binds parameters safely with `setString`/`setInt`, preventing SQL injection and handling special characters automatically.

2. **Q: Why is `PBKDF2WithHmacSHA256` with a random salt used instead of plain SHA-256 or MD5?**  
   **A:** Plain hashes are vulnerable to rainbow-table and brute-force attacks. A unique 16-byte `SecureRandom` salt prevents precomputed table attacks, and 65,536 PBKDF2 iterations intentionally slow down brute-force attempts.

3. **Q: How does QFlow prevent starvation or unfair ordering when two tokens have the same priority?**  
   **A:** The `ORDER BY` sorts first by priority rank (`EMERGENCY` = 1, `SENIOR` = 2, `NORMAL` = 3) and breaks ties chronologically (`t.created_at ASC`, FIFO within each priority tier).

4. **Q: Why did `TerminalUI` replace `sc.nextInt()` with `Integer.parseInt(sc.nextLine().trim())`?**  
   **A:** `sc.nextInt()` throws `InputMismatchException` on non-numeric text and leaves the newline `\n` in the buffer (causing the next `sc.nextLine()` to read an empty string). Reading full lines and catching `NumberFormatException` eliminates both bugs.

5. **Q: How can the snowfall animation run continuously while waiting for the user to press `[ENTER]`?**  
   **A:** A separate daemon thread blocks on `sc.nextLine()` and updates an `AtomicBoolean` flag when `[ENTER]` is pressed, while the main thread renders frames every `95 ms` using `\u001B[H` cursor repositioning until the flag becomes `true`.

6. **Q: How does `SoundEffects` generate sound without `.wav` or `.mp3` files?**  
   **A:** It computes raw 16-bit signed PCM waveform samples (25%-duty pulse wave + triangle wave with exponential decay) at 44,100 Hz in a `byte[]` buffer and streams them to the OS audio mixer via `javax.sound.sampled.SourceDataLine`.

7. **Q: What happens if two sounds trigger rapidly (e.g., pressing `[ENTER]` during the startup melody)?**  
   **A:** `SOUND_SEQ.incrementAndGet()` invalidates the previous sound's ID and `stopActiveLine()` stops/closes the active `SourceDataLine`, so the new sound plays immediately without overlapping.

8. **Q: How does `ReportsDAO.generateAllReportsParallel()` execute reports concurrently?**  
   **A:** It submits 3 tasks to an `ExecutorService` (`Executors.newFixedThreadPool(3)`), receives `Future<?>` handles, calls `executor.shutdown()`, and awaits completion in a monitoring thread using `future.get()`.

9. **Q: Why are `NotificationMonitor` and `SoundEffects` threads marked as daemon threads (`setDaemon(true)` / shutdown on exit)?**  
   **A:** Daemon threads (and explicit `scheduler.shutdown()` in `stopMonitoring()`) ensure background threads never keep the JVM alive after the user exits the application.

10. **Q: How do you disable colors or sound if running in a plain log/CI environment?**  
    **A:** Set `NO_COLOR=1` to disable ANSI escape codes and `QFLOW_MUTE=1` to silence `SoundEffects`.

---

## 7. Quick Run Cheat Sheet (For Demo Day)

```bash
# Compile (Java 17 target)
mkdir -p target/classes
javac --release 17 -d target/classes $(find src/main/java -name "*.java")

# Run UI + Snowfall + Mario 8-bit Sound
java -cp target/classes com.qflow.app.Main

# Run with MySQL Connector/J on classpath (full DB mode)
java -cp "target/classes:path/to/mysql-connector-j-9.5.0.jar" com.qflow.app.Main

# Optional flags
QFLOW_MUTE=1 java -cp target/classes com.qflow.app.Main   # Silent mode
NO_COLOR=1   java -cp target/classes com.qflow.app.Main   # Plain text mode
```
