# CodeAlpha_AIChatbot

A rule-based AI chatbot ("CodeBot") in Java with **two interfaces**: a console chat and a Swing GUI.
Built for the CodeAlpha Java Internship (Task 3). No external libraries - only the JDK.

## Features
- Text normalization (lowercase, punctuation removal, plural stemming)
- Keyword / phrase intent matching with scoring
- Typo tolerance (e.g. `helo`, `intership`, `submision` still work)
- FAQ knowledge base in a plain text file (`faq.txt`) - edit answers without touching code
- Helpful fallback that suggests topics when the question is not understood
- Small memory: `my name is Aman` -> bot remembers your name
- Dynamic answers (`{time}`, `{date}`, `{name}`, `{topics}`)
- Swing GUI: chat bubbles, topic buttons, typing indicator, clear chat

## Project structure
| File | Purpose |
|------|---------|
| `TextNormalizer.java` | cleaning, stemming, typo similarity |
| `Intent.java` | keywords + answers + scoring |
| `KnowledgeBase.java` | loads `faq.txt` |
| `ChatBot.java` | main logic: pick best intent, fallback, name memory |
| `BotReply.java` | reply text + matched intent |
| `ConsoleApp.java` | console chat loop (`exit` to quit) |
| `GuiApp.java` | Swing chat window |
| `Main.java` | entry point |
| `ChatBotTests.java` | simple test runner |
| `faq.txt` | the FAQ data |

## Setup & run
Requires JDK 11 or newer. Run all commands from the project folder (where `faq.txt` is).
```bash
javac *.java
java Main            # asks: 1. Console  2. GUI
java Main console    # console directly
java Main gui        # GUI directly
java ChatBotTests    # run the tests
```

## Adding your own FAQ
Open `faq.txt` and add a block:
```
[fees]
topic: Fees
keywords: fee, fees, cost, price, free
answer: Please check the official website for the latest information.
```
Restart the program - done. Keywords can be single words or phrases. A phrase match scores
higher than a single word. Keywords shorter than 5 letters need an exact match (typo tolerance
is only used for longer words, to avoid wrong matches).

## How matching works
1. Input is normalized: `"Hello!!  What INTERNSHIPS?"` -> `hello what internship`
2. Each intent is scored: exact word = 2 points per word, close typo = 1.5 points
3. The highest score wins (minimum 1.5); otherwise the fallback with suggested topics is shown

## Tests
`ChatBotTests` checks greetings, FAQs, typos, name memory, unknown queries and empty input.
