# Snakes and Ladders - Low Level Design (LLD)

A Java-based implementation of the classic Snakes and Ladders board game following Object-Oriented Design principles and the Strategy Pattern for extensibility.

## Requirements

### Game Rules
- The game is played on a board with numbered cells, typically M*N cells in size.
- The board has a predefined set of snakes and ladders connecting certain cells.
- Multiple players participate, each represented by a unique game piece.
- Players take turns rolling a dice to determine the number of cells to move forward.
- If a player lands on a cell with the head of a snake, they slide down to the cell with the tail of the snake.
- If a player lands on a cell with the base of a ladder, they climb up to the cell at the top of the ladder.
- The game continues until one of the players reaches the final cell on the board.

### Strategy Extensibility
- **Winning Strategies**: The game should support multiple strategies for determining a winner:
  - `>= boardSize`: Player wins by reaching or exceeding the final cell (default).
  - `== boardSize`: Player must land exactly on the final cell; rolling too high bounces back.
  - Custom strategies can be added by implementing `IWinningStrategy`.
- **Rolling/Turn Strategies**: The game should support multiple strategies for determining turn order:
  - **Circular (Round Robin)**: Players take turns in a fixed repeating order.
  - **Highest Score Last Round**: Player with the highest score in the previous round goes first.
  - **Lowest Overall Score**: Player with the lowest overall score gets the next turn.
  - Custom strategies can be added by implementing `ITurnStrategy`.

### Concurrent Game Sessions
- The game should handle multiple game sessions concurrently, allowing different groups of players to play independently.
- Each game session runs on a separate thread using a thread pool (`ExecutorService`).

### Validations
- Snake: Head position must be greater than tail position (`start > end`).
- Ladder: Base position must be less than top position (`start < end`), and base must be at least cell 1.
- Board: No overlapping items (duplicate start cells), no conflicts between snake tails and ladder bases.

## Architecture Overview

The project uses a modular design with clear separation of concerns. Core entities are modeled as classes, while behavioral variations (winning conditions, turn order) are abstracted into strategy interfaces for easy extension.

```
┌─────────────────────┐     ┌──────────────────────┐
│       Game          │────>│       Board           │
├─────────────────────┤     ├──────────────────────┤
│ - gameId: int       │     │ - boardId: int        │
│ - board: Board      │     │ - boardSize: int      │
│ - dice: Dice        │     │ - boardItems: Map     │
│ - hasWon: Boolean   │     ├──────────────────────┤
│ - gameStatus: Enum  │     │ + move(Player, Dice)  │
│ - turnStrategy      │     │ + generateFinalPos()  │
│ - winningStrategy   │     └──────────────────────┘
├─────────────────────┤                │
│ + play()            │                │ has many
└─────────────────────┘                ▼
                              ┌──────────────────────┐
                              │    BoardItem          │
                              ├──────────────────────┤
                              │ # start: int          │
                              │ # end: int            │
                              ├──────────────────────┤
                              │ + getStart(): int     │
                              │ + getEnd(): int       │
                              └──────────────────────┘
                                         ▲
                                ┌────────┴────────┐
                                │                 │
                            ┌───────┐       ┌────────┐
                            │ Snake │       │ Ladder │
                            └───────┘       └────────┘

               ┌─────────────────────┐
               │    Dice              │
               ├──────────────────────┤
               │ - maxFaces: int      │
               │ - random: Random     │
               ├──────────────────────┤
               │ + getRandomNumber()  │
               └──────────────────────┘

┌──────────────────┐      ┌──────────────────────────┐
│ IWinningStrategy │      │    ITurnStrategy          │
├──────────────────┤      ├──────────────────────────┤
│ + won(Player)    │      │ + getNextPlayer():Player │
└────────┬─────────┘      └────────────┬─────────────┘
         │                             │
         │                             │
┌────────▼─────────┐      ┌────────────▼─────────────┐
│DefaultWinning    │      │   RoundRobinStrategy      │
│  Strategy        │      ├──────────────────────────┤
├──────────────────┤      │ - players: Queue<Player> │
│ - boardSize: int │      ├──────────────────────────┤
├──────────────────┤      │ + getNextPlayer()        │
│ + won(Player)    │      └──────────────────────────┘
└──────────────────┘
```

## Entities

### Game
Represents a single game session orchestrating players, board, dice, and strategies.

| Field | Type | Description |
|-------|------|-------------|
| gameId | int | Unique identifier for the game |
| board | Board | The game board with snakes and ladders |
| dice | Dice | Dice used for rolling numbers |
| hasWon | Boolean | Flag indicating if game is complete |
| gameStatus | GameStatus | Current status (NOT_STARTED, STARTED, FINISHED) |
| turnStrategy | ITurnStrategy | Strategy for deciding whose turn it is |
| winningStrategy | IWinningStrategy | Strategy for determining the winner |

**play()**: Main game loop — alternates players using the turn strategy, moves pieces on the board via dice rolls, and checks win condition after each move. Updates game status from STARTED to FINISHED when a player wins.

### Board
The playing board containing all snakes and ladders.

| Field | Type | Description |
|-------|------|-------------|
| boardId | int | Unique board identifier |
| boardSize | int | Number of cells on the board (e.g., 40, 100) |
| boardItems | Map<Integer, Integer> | Mapping of start->end positions for snakes and ladders |

**move(Player, Dice)**: Rolls the dice, calculates new position, checks for snake/ladder transitions at the landing cell, and updates the player's position. Prints status messages for dice rolls, ladder climbs, and snake slides.

**generateFinalPosition(int position)**: Checks if the given cell has a snake head or ladder base. Returns the corresponding end position, or the original position if none exists.

### BoardItem (abstract)
Base class for board obstacles/boosts.

| Field | Type | Description |
|-------|------|-------------|
| start | int | Starting cell (snake head / ladder base) |
| end | int | Ending cell (snake tail / ladder top) |

### Snake
Extends `BoardItem`. Moves the player downward from head to tail.

**Validation**: Snakes head must be greater than snake tail (`start > end`). Throws `IllegalArgumentException` if validation fails.

### Ladder
Extends `BoardItem`. Moves the player upward from base to top.

**Validation**:
- Ladder base must be less than ladder top (`start < end`)
- Ladder base must be at least cell 1 (`start >= 1`)
- Throws `IllegalArgumentException` if validation fails.

### Player
Represents a player participating in the game.

| Field | Type | Description |
|-------|------|-------------|
| playerId | int | Unique player identifier |
| playerName | String | Player's display name |
| currentRolledNumber | int | Last dice roll value recorded |
| position | int | Current cell position (starts at 0, meaning before the first cell) |

### Dice
Standard dice for random number generation.

| Field | Type | Description |
|-------|------|-------------|
| maxFaces | int | Number of faces (e.g., 6 for a standard dice) |

**getRandomNumber()**: Returns a random integer between 1 and maxFaces (inclusive) using `java.util.Random`.

### GameStatus (Enum)

| Value | Description |
|-------|-------------|
| NOT_STARTED | Game has not begun |
| STARTED | Game is in progress |
| FINISHED | A player has won |

## Strategy Pattern

### IWinningStrategy
Interface for defining win conditions. Supports extension with different winning rules.

| Method | Description |
|--------|-------------|
| `Boolean won(Player player)` | Checks if the given player has met the winning condition |

#### DefaultWinningStrategy
**Win condition**: `player.getPosition() >= boardSize`

The player wins by reaching or exceeding the final cell on the board. This is the standard "at least" winning rule commonly used in Snakes and Ladders.

### ITurnStrategy
Interface for defining player turn order. Supports extension with different turn-ordering rules.

| Method | Description |
|--------|-------------|
| `Player getNextPlayer()` | Returns the next player who should take a turn |

#### RoundRobinStrategy
Players take turns in a fixed circular order using a `Queue<Player>`.

**Logic**:
1. `poll()` the player at the front of the queue
2. `add()` that player back to the rear of the queue
3. Return the player as the current turn

This ensures fair, repeating turn order throughout the game.

## Future Extension Points

The architecture supports adding new strategies without modifying existing code:

### Additional Winning Strategies
- **ExactWinningStrategy**: Player must land exactly on the final cell (`position == boardSize`). Rolling too high results in staying at current position or bouncing back.
- Custom win conditions can be added by implementing `IWinningStrategy`.

### Additional Turn/Rolling Strategies
- **HighestScoreLastRoundStrategy**: After each full round, sort players by score descending — the player with the highest score goes first in the next round.
- **LowestOverallScoreStrategy**: The player with the lowest overall score gets the next turn, providing a catch-up mechanic.
- Custom turn orders can be added by implementing `ITurnStrategy`.

### GameManager (Concurrent Sessions)
- Use `ExecutorService` / thread pool to run multiple independent game sessions concurrently.
- Each game runs in its own thread, allowing different groups of players to play independently.
- Manages game lifecycle (create, start, shutdown) across multiple sessions.

## How to Run

```bash
cd /path/to/SnakesAndLadders
javac -d out src/**/*.java
java -cp out SnakesAndLaddersDemo
```

Or open the project in IntelliJ IDEA and run `SnakesAndLaddersDemo.java`.

## Demo

`SnakesAndLaddersDemo.java` demonstrates:
- Creating a board (size 40) with snakes (20->2, 26->4) and ladders (3->16, 9->23)
- Adding 3 players (Alice, Bob, Prakash)
- Using `RoundRobinStrategy` for turn order
- Using `DefaultWinningStrategy` (>= 40) for win condition
- Running a full game to completion with turn-by-turn output

### Sample Output
```
Snakes and Ladders!
Game has Started

Alice current score : 0
Alice rolled 4
Alice has hit ladder and jumped from 4 to 16
Final Position : 16

Bob current score : 0
Bob rolled 2
Final Position : 2

...

Alice has won with score 40