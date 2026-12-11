# CodeAlpha Java Programming Internship - Projects

![Java](https://img.shields.io/badge/Java-11%2B-orange?logo=openjdk&logoColor=white)
![Build](https://img.shields.io/badge/build-javac-blue)
![Dependencies](https://img.shields.io/badge/external%20libraries-none-brightgreen)
![Tasks](https://img.shields.io/badge/tasks%20completed-3%2F3-success)

Three Java applications built during the **CodeAlpha Java Programming Internship**. Each project is written in plain Java using only the JDK: no external libraries or frameworks. The projects focus on clean object-oriented design, input validation, file persistence and building user interfaces in several forms (console, Swing desktop GUI and a browser front-end).

| # | Project | Interface | Key concepts |
|---|---------|-----------|--------------|
| 1 | [Student Grade Tracker](#task-1---student-grade-tracker) | Console | Collections, validation, aggregation |
| 2 | [Stock Trading Platform](#task-2---stock-trading-platform) | Console + Swing GUI | OOP design, business rules, CSV persistence |
| 3 | [AI Chatbot (CodeBot)](#task-3---ai-chatbot-codebot) | Console + Swing GUI + Web | Text processing, intent scoring, embedded HTTP server |

---

## Repository structure

```
CodeAlpha_JavaInternship/
├── README.md
├── CodeAlpha_StudentGradeTracker/
│   ├── Student.java
│   └── Main.java
├── CodeAlpha_StockTradingPlatform/
│   ├── Stock.java  PortfolioItem.java  Transaction.java  TradeException.java
│   ├── TradingAccount.java  Market.java  DataStore.java
│   ├── ConsoleApp.java  GuiApp.java  Main.java
└── CodeAlpha_AIChatbot/
    ├── TextNormalizer.java  Intent.java  KnowledgeBase.java  ChatBot.java  BotReply.java
    ├── ConsoleApp.java  GuiApp.java  WebServer.java  Main.java  ChatBotTests.java
    ├── faq.txt
    └── web/  (index.html, style.css, script.js)
```

## Quick start

**Requirements:** JDK 11 or newer (`javac -version` to check).

```bash
# Task 1 - Student Grade Tracker
cd CodeAlpha_StudentGradeTracker
javac *.java && java Main

# Task 2 - Stock Trading Platform
cd CodeAlpha_StockTradingPlatform
javac *.java
java Main gui            # or: java Main console

# Task 3 - AI Chatbot (run from inside its folder so faq.txt is found)
cd CodeAlpha_AIChatbot
javac *.java
java Main web            # then open http://localhost:8080
java Main gui            # or: java Main console
java ChatBotTests        # run the automated checks
```

---

## Task 1 - Student Grade Tracker

A console application for recording students and their marks and generating a summary report.

### Features
- Add students with multiple marks, or add more marks to an existing student
- Strict input validation: marks must be numbers between 0 and 100; invalid text, negative numbers, values above 100 and empty names are rejected and re-requested, so the program never crashes on bad input
- Per-student average, plus class average, highest and lowest score (with the student who achieved them)
- Formatted summary report

### Design
- `Student` - data model holding the name and a `List<Double>` of marks, with `getAverage()`, `getHighest()` and `getLowest()`
- `Main` - menu loop, input handling (`Scanner`), calculation helpers and report printing; students are kept in an `ArrayList<Student>`

### Sample output
```
=============== SUMMARY REPORT ===============
Name            Marks                     Average
----------------------------------------------
Aman            85.0, 92.5, 78.0          85.17
Riya            100.0, 0.0                50.00
----------------------------------------------
Class Average : 71.10
Highest Score : 100.0 (Riya)
Lowest Score  : 0.0 (Riya)
==============================================
```

### Edge cases handled
Empty list (friendly message instead of a report), single student, boundary marks `0` and `100`, non-numeric input, and end of input.

---

## Task 2 - Stock Trading Platform

A virtual trading simulator where a user can view market prices, buy and sell stocks, and track a portfolio with profit/loss. It ships with two front-ends that share the same core logic.

### Features
- Market of 7 sample stocks (TCS, INFY, HDFC, RELIANCE, WIPRO, ITC, SBIN) with simulated price movement of up to +/-3% per refresh
- **Buy:** checks the cash balance, reduces cash, increases holdings
- **Sell:** checks the number of shares owned, adds proceeds to cash, reduces holdings
- Weighted average buy price is recalculated on every purchase
- Portfolio valuation at current market prices: holdings value, total value, profit/loss in amount and percent
- Full transaction history (type, symbol, quantity, price, timestamp)
- **Persistence:** balance, holdings, prices and history are saved to CSV files in a `data/` folder and reloaded on the next start
- Starting balance: Rs. 1,00,000

### Architecture

| Class | Responsibility |
|-------|----------------|
| `Stock` | symbol, name, current and previous price, change % |
| `PortfolioItem` | symbol, quantity, average buy price |
| `Transaction` | BUY/SELL record with timestamp, CSV (de)serialisation |
| `TradingAccount` | cash balance, portfolio map, history; `buyStock`, `sellStock`, valuation |
| `Market` | stock catalogue and price simulation |
| `DataStore` | CSV save/load (`market.csv`, `account.csv`, `portfolio.csv`, `transactions.csv`) |
| `TradeException` | domain error for invalid trades (insufficient funds, not enough shares, bad quantity) |
| `ConsoleApp` / `GuiApp` | presentation layer only; no business logic inside the UI |

Business rules live in `TradingAccount`; both UIs call the same methods, which keeps the logic testable and the interfaces interchangeable.

### Interfaces
- **Console:** numbered menu for market view, price refresh, buy, sell, portfolio, history, save and exit
- **Swing GUI:** dashboard cards (cash, holdings, total value, profit/loss), market table with coloured change %, trade panel with live estimated total, portfolio and transaction tabs, optional live price updates every 3 seconds, custom-painted rounded buttons and a status bar

### Verified scenarios
Buy and sell flows, insufficient balance, selling more shares than owned, invalid input (text, unknown symbol, zero or negative quantity), partial sell, and data reload after restarting the program.

---

## Task 3 - AI Chatbot (CodeBot)

A rule-based chatbot that answers FAQs using normalization, keyword/phrase intent scoring and typo tolerance. It runs in the console, in a Swing window, or in the browser.

### How it works
1. **Normalize:** lowercase, strip punctuation, collapse whitespace, light stemming (`internships` -> `internship`)
2. **Score every intent:** an exact word or phrase match scores 2 points per word; a close typo match on a longer word scores 1.5 (edit distance with first-letter check, so `helo`, `intership` and `submision` still resolve)
3. **Pick the best match** above a confidence threshold; otherwise return a fallback that lists the topics the bot knows
4. **Render the answer:** placeholders such as `{name}`, `{time}`, `{date}` and `{topics}` are filled in at reply time

### Features
- FAQ knowledge base in a plain text file (`faq.txt`): add or change answers without touching the code
- Multiple answer variants per intent, chosen at random
- Conversation memory: `my name is Aman` -> the bot remembers and uses the name
- Helpful fallback with suggested topics and graceful handling of empty or punctuation-only input
- Three front-ends: console (`exit` to quit), Swing GUI (chat bubbles, topic buttons, typing indicator, clear chat) and a responsive web page

### Architecture

| Class / file | Responsibility |
|--------------|----------------|
| `TextNormalizer` | cleaning, stemming, edit-distance similarity |
| `Intent` | keywords, answers and scoring |
| `KnowledgeBase` | parser for `faq.txt` (falls back to minimal built-in data) |
| `ChatBot` | intent selection, fallback, name memory, placeholder rendering |
| `WebServer` | built-in `com.sun.net.httpserver` server: serves `web/` and exposes the chat API |
| `ConsoleApp`, `GuiApp`, `web/` | the three user interfaces |
| `ChatBotTests` | dependency-free test runner |

### Web API (used by the browser front-end)

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/welcome` | welcome message |
| GET | `/api/topics` | list of topic buttons |
| POST | `/api/chat` | body: user message, returns `{reply, intent}` |
| POST | `/api/ask-topic` | body: intent name, returns the topic's answer |

Only the three front-end files are served as static content, so nothing else in the project folder is exposed. The browser page inserts replies with `textContent`, which prevents HTML injection.

### Extending the FAQ
```
[fees]
topic: Fees
keywords: fee, fees, cost, price
answer: Please check the official website for the latest information.
```
Add the block to `faq.txt` and restart. Keywords shorter than five letters require an exact match; typo tolerance applies to longer words to avoid false matches.

### Testing
`java ChatBotTests` runs 29 checks covering greetings, FAQs, typos, name memory, unknown queries and empty input.

---

## Skills demonstrated

| Area | Where |
|------|-------|
| Object-oriented design (encapsulation, separation of concerns) | Tasks 1-3 |
| Collections and generics (`ArrayList`, `Map`, `List`) | Tasks 1-3 |
| Input validation and defensive programming | Tasks 1-3 |
| Custom exceptions and domain rules | Task 2 |
| File I/O and CSV persistence (`java.nio.file`) | Task 2, Task 3 (`faq.txt` parsing) |
| Java Swing: layouts, custom painting, tables, timers | Tasks 2, 3 |
| `java.time` date and time handling | Tasks 2, 3 |
| Text processing, scoring and fuzzy matching | Task 3 |
| Embedded HTTP server and REST-style API | Task 3 |
| HTML, CSS and JavaScript front-end (fetch API) | Task 3 |
| Automated testing without frameworks | Task 3 |

## Possible improvements
- Task 1: save students to a file and add per-subject grading with letter grades
- Task 2: fetch real market data from an API and add limit orders
- Task 3: add a scoring weight per keyword, multi-turn context and an admin page to edit the FAQ

## Author

**<Your Name>**
GitHub: [@your-username](https://github.com/omkark1558-byte/) | LinkedIn: [your-profile](https://www.linkedin.com/in/omkarkale2004/) | Email: omkark1558@gmail.com

*Developed as part of the CodeAlpha Java Programming Internship.*
