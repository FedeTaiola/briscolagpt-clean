# 🃏 BriscolaGPT

> **University project** for the *Programmazione ad Oggetti* course  
> Bachelor's Degree in Computer Engineering — Università degli Studi di Brescia (UniBS), A.Y. 2023/2024

---

## 📋 Project Overview

**BriscolaGPT** is a Java desktop application that implements the classic Italian card game *Briscola*, featuring an AI opponent powered by the OpenAI GPT-4 API. The game offers multiple play modes including single-player vs AI, local multiplayer, and online multiplayer.

The application follows a strict **MVC (Model-View-Controller)** architecture and uses JavaFX for the graphical interface.

---

## 👥 Team

| Name | GitHub |
|---|---|
| Federico Taiola | [@FedeTaiola](https://github.com/FedeTaiola) |
| Matteo Sarti | [@matteosarti23](https://github.com/matteosarti23) |
| Davide Venturelli | [@DaVent03](https://github.com/DaVent03) |

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Core language |
| JavaFX | GUI framework |
| OkHttp | HTTP client for OpenAI API calls |
| OpenAI GPT-4 API | AI opponent decision-making |
| JSON (org.json) | API request/response parsing |
| Java Sockets | Online multiplayer (Client/Server) |

---

## ✨ Features

- 🤖 **AI opponent via GPT-4** — sends the current game state to ChatGPT and gets the optimal card to play back
- 🎮 **Multiple game modes:**
  - Single player vs Bot (Easy / Medium / Extreme difficulty)
  - Single player vs GPT-4 AI
  - Local multiplayer (2 players on same machine)
  - Online multiplayer (Client/Server via Java Sockets)
  - Team mode (2 vs 2 against bots)
- 🃏 **Two card sets supported** — Bresciane and Napoletane
- 🖼️ **Full graphical interface** — built with JavaFX, custom assets and fonts
- 🔄 **Full Briscola rules** — trump suit, card values (Ace=11, Three=10, King=4, ...), win conditions

---

## 🏗️ Architecture

```
src/it/unibs/briscolagpt/
├── Main.java                   # Entry point (single player)
├── MainMultiplayer.java        # Entry point (multiplayer)
├── controller/
│   ├── Controller.java
│   ├── BriscolaController.java
│   └── MenuController.java
├── model/
│   ├── BriscolaModel.java
│   ├── Game.java
│   ├── Card.java
│   ├── Deck.java
│   ├── Player.java
│   ├── Bot.java                # AI bot logic (rule-based)
│   ├── ChatGPTClient.java      # GPT-4 integration
│   ├── Serie.java
│   └── ...
├── view/
│   ├── BriscolaFrame.java
│   ├── BriscolaView.java
│   ├── MenuFrame.java
│   └── ...
└── online/
    ├── Server.java             # Multiplayer server
    ├── Client.java             # Multiplayer client
    └── ClientConnection.java
```

---

## ⚙️ Setup & Configuration

### 1. OpenAI API Key

The GPT-4 mode requires a valid OpenAI API key. Set it as an environment variable before running:

**Windows (CMD):**
```cmd
set OPENAI_API_KEY=your_key_here
```

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="your_key_here"
```

**macOS/Linux:**
```bash
export OPENAI_API_KEY=your_key_here
```

Alternatively, replace `YOUR_OPENAI_API_KEY_HERE` directly in `ChatGPTClient.java` (not recommended for shared environments).

### 2. Build & Run

Open the project in **IntelliJ IDEA** or **Eclipse**, ensure JavaFX is configured in the SDK, then run:
- `Main.java` — for single player / vs AI modes
- `MainMultiplayer.java` — for online multiplayer

---

## 📄 License

© 2024 Taiola Federico, Sarti Matteo, Venturelli Davide  
University project — all rights reserved.
