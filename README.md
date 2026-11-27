
# 🎮 DUELX – Multiplayer Pong Arena

**DUELX** is a Java-based desktop gaming application that brings the classic Pong experience into a modern multiplayer environment. Built using Java Swing and AWT, the application features an interactive graphical interface, paddle and ball movement, score tracking, and network-based multiplayer functionality.

---

## ✨ Features

- **Interactive Welcome Screen:** Dedicated interface with options to play, host, join, access settings, and exit.
- **Classic Pong Gameplay:** Two paddles, a moving ball, collision detection, and score tracking.
- **Two-Player Mode:** Supports two-player gameplay.
- **Network Communication:** Uses Java Socket Programming for host-and-join multiplayer connections over a local network.
- **Keyboard Controls:** Responsive paddle movement using keyboard inputs.
- **Graphical User Interface:** Dark-themed interface with cyan and pink accents, built using Java Swing and AWT.
- **Standalone Desktop Application:** Can be packaged as a Windows installer using jpackage.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Core programming language |
| Java Swing | Graphical user interface |
| Java AWT | Graphics rendering and event handling |
| Socket Programming | Client-server communication |
| TCP/IP | Network communication |
| Maven | Project management and build automation |
| NetBeans IDE | Development environment |

## 🎮 Game Controls

| Player | Move Up | Move Down |
|---|---|---|
| Player 1 | W | S |
| Player 2 | ↑ | ↓ |

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK) 21 or later
- Apache NetBeans IDE (recommended)
- Apache Maven

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/varaligupta/DUELX.git
   ```

2. Navigate to the project directory:

   ```bash
   cd DUELX
   ```

3. Open the project in NetBeans as an existing Maven project.

4. Build the project:

   ```bash
   mvn clean package
   ```

5. Run the application:

   ```bash
   java -cp target/DUELX-1.0-SNAPSHOT.jar com.duelx.DUELX
   ```

Alternatively, run the project directly through NetBeans.

## 🌐 Multiplayer Setup

DUELX includes a host-and-join networking mode.

### Hosting a Game

1. Launch DUELX.
2. Select **HOST GAME**.
3. Keep the host application running.
4. Find the host computer's IPv4 address using `ipconfig`.

### Joining a Game

1. Launch DUELX on another computer.
2. Select **JOIN GAME**.
3. Enter the host computer's IPv4 address.
4. Connect to the host over the same local network.

**Note:** Both computers should be connected to the same Wi-Fi or local network. Allow DUELX through Windows Firewall on private networks if prompted. The host uses TCP port `5000`.

## 📁 Project Structure

```text
DUELX/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── duelx/
│                   ├── DUELX.java
│                   ├── game/
│                   │   ├── Ball.java
│                   │   ├── Paddle.java
│                   │   └── GamePanel.java
│                   ├── network/
│                   │   ├── GameClient.java
│                   │   └── GameServer.java
│                   └── ui/
│                       ├── GameFrame.java
│                       └── WelcomeFrame.java
├── pom.xml
├── .gitignore
└── README.md
```

## 🏗️ Architecture

DUELX is organized into three main modules:

- **UI Module:** Handles application windows, navigation, and user interaction.
- **Game Module:** Manages game objects, paddle movement, ball physics, collision detection, and rendering.
- **Network Module:** Manages client-server communication and multiplayer game state synchronization.

## 🔮 Future Enhancements

- Fully customizable game settings.
- Sound effects and background music.
- Enhanced game modes and difficulty levels.
- Improved visual effects and animations.
- Additional multiplayer and matchmaking options.

## 👩‍💻 Developer

**Varali Gupta**

B.Tech – Computer Science and Engineering  
Banasthali Vidyapith

GitHub: [@varaligupta](https://github.com/varaligupta)

---

*DUELX – Challenge your reflexes. Compete. Conquer.*
