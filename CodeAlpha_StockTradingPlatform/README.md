# CodeAlpha_StockTradingPlatform

A virtual stock trading simulator in Java with **two interfaces**: a console menu and a Swing GUI.
Built for the CodeAlpha Java Internship (Task 2).

## Features
- Sample market (TCS, INFY, HDFC, RELIANCE, WIPRO, ITC, SBIN) with simulated price changes (+/-3%)
- Buy / sell with balance and share-count validation
- Portfolio with average buy price, current value, profit/loss (amount and %)
- Full transaction history (type, symbol, quantity, price, timestamp)
- CSV persistence: data is saved automatically and reloaded on the next start
- Swing GUI: dashboard cards, market table, trade panel, portfolio and transactions tabs, live price toggle

## Project structure
| File | Purpose |
|------|---------|
| `Stock.java` | symbol, name, price, previous price |
| `PortfolioItem.java` | symbol, quantity, average buy price |
| `Transaction.java` | type (BUY/SELL), symbol, quantity, price, timestamp |
| `TradingAccount.java` | cash balance, portfolio map, history, `buyStock` / `sellStock`, valuation |
| `Market.java` | stock list and price simulation |
| `DataStore.java` | CSV save/load (`data/` folder) |
| `TradeException.java` | validation errors for trades |
| `ConsoleApp.java` | console UI |
| `GuiApp.java` | Swing UI |
| `Main.java` | entry point |

## Run
Requires JDK 11 or newer.
```bash
javac *.java
java Main            # asks: 1. Console  2. GUI
java Main console    # console directly
java Main gui        # GUI directly
```
Starting balance: Rs. 1,00,000. Saved data lives in the `data/` folder (delete it to reset).

## Test cases checked
- Buy a stock (balance reduces, holding added, transaction recorded)
- Sell shares (balance increases, holding reduced/removed)
- Insufficient balance and selling more shares than owned (rejected with message)
- Invalid input (text, unknown symbol, zero/negative quantity)
- Restart: balance, holdings, prices and history reload from CSV
