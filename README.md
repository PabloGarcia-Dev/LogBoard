<p align="center">
  <img width="420" alt="LogBoard" src="https://github.com/user-attachments/assets/7ea08006-6e0c-44a6-8eac-73f8c4492edd" />

</p>

<p align="center">
  Keep score at the table. Remember every result.
</p>

---

LogBoard is an Android app that keeps score for board and table games while you play, and saves every result so your group can see who wins the most, game by game. Each game has its own scoring screen, every change is saved instantly, and unfinished games can be resumed later.

Built in Java with Room for CEN 4360 (Mobile Software Development) at the University of Central Florida.

## Features

- **Five games, each with its own screen:** Magic: The Gathering (Commander), Mini Golf, Dominoes, Uno and Scrabble
- **Resume any game:** progress saves on every tap, so a game survives rotation, closing the app or a pause
- **Leaderboard and podium:** players ranked by total wins, with a gold/silver/bronze podium for the top three
- **Player profiles:** wins, games played, win rate and a per-game breakdown, in each player's own color
- **Unique player colors:** every player gets a color no one else has, used everywhere they appear
- **Favorites:** long-press a game to pin it to the top of the Games tab
- **Built-in rules:** expandable instructions for every game
- **Portrait and landscape:** every screen has a layout for both orientations

## Games

| Game | Players | Scoring | How it ends |
| --- | --- | --- | --- |
| Magic: The Gathering (Commander) | 2–6 | Life starts at 40; tap ±1, long-press ±5; panels face each player around the table | Last player above 0 life wins |
| Mini Golf | 1–6 | Strokes per hole (0–10) across 18 holes | Lowest total wins; ties share the win |
| Dominoes (double-six) | 2–4 | Tap the hand winner and enter the pips left | First to 100 |
| Uno | 2–6 | Tap the round winner and enter the card points | First to 500 |
| Scrabble | 2–4 | Turn order rotates by seat; enter each word score (0 = pass) | Players end the game; highest score wins |

## Getting started

**Requirements**
- Android Studio (latest stable)
- An Android device or emulator running Android 8.0 (API 26) or newer

**Run it**
1. Clone the repository:
   ```bash
   git clone <repository-url>
   ```
2. Open the project folder in Android Studio and let Gradle sync.
3. Pick a device or emulator and press **Run**.

The five games are added to the database automatically on first launch. Add players from the Players tab or from Player Select, then start a game.

## How it works

### Navigation

One `MainActivity` hosts the three tabs as Fragments: a bottom navigation bar in portrait and a navigation rail in landscape. Everything else is its own Activity.

| Screen | Type | Purpose |
| --- | --- | --- |
| Games, Players, Instructions | Fragments | The three tabs |
| Player Select | Activity | Choose players, search, add new ones |
| MTG, Mini Golf, Dominoes, Uno, Scrabble | Activities | One scoring screen per game (Uno extends the Dominoes screen) |
| Profile | Activity | A player's stats, with Delete Player |

### Data model

Data is stored locally in a Room (SQLite) database with four tables:

| Table | Holds | Relationships |
| --- | --- | --- |
| `Game` | Name, type, description, rules, icon, favorite flag | One game has many rounds |
| `Player` | Name and a unique color | One player has many round stats |
| `Round` | One played session of a game: name, start date, completed flag | Belongs to a game; has many round stats |
| `RoundStat` | One player's result in one round: seat, score, life, per-game details, won | Links players and rounds |

- Wins, games played and win rates are **computed with SQL queries**, not stored, so they never fall out of sync.
- Foreign keys use `CASCADE`, so deleting a player or a round removes their stats automatically.
- A unique index on `playerColor` means the database itself blocks two players from sharing a color.

### Project structure

```
app/src/main/java/com/example/logboard/
├── MainActivity.java              # Tab host
├── GamesFragment.java             # Games tab
├── PlayersFragment.java           # Players tab
├── InstructionsFragment.java      # Instructions tab
├── PlayerSelectActivity.java
├── ProfileActivity.java
├── MtgGameActivity.java
├── MiniGolfGameActivity.java
├── DominoGameActivity.java
├── UnoGameActivity.java           # Extends DominoGameActivity
├── ScrabbleGameActivity.java
├── GameScreens.java               # Maps a game type to its screen
├── PauseMenu.java                 # Shared pause / save / leave dialog
├── AddPlayerDialog.java           # Shared add-player dialog
├── LogBoardDatabase.java          # Room database + seeded games
├── Game.java, Player.java, Round.java, RoundStat.java      # Entities
├── *DAO.java                      # Data access objects
└── *Adapter.java                  # RecyclerView adapters
```

## Built with

- **Java**
- **Room** for local storage
- **RecyclerView**, **Fragments** and **Material Components** (bottom navigation, navigation rail, dialogs)

## Team
- **Pablo Garcia**
- **Zachary Mubaied**

Made for CEN 4360 at the University of Central Florida, Fall 2026.
