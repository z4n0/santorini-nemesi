# Santorini — Nemesi Edition

Networked implementation of the Santorini board game, built for the Software Engineering final project at Politecnico di Milano. It includes a multi‑client socket server, a JavaFX client, undo support, God powers, and design artefacts (UML, flow charts, slides) used during the project.

## Table of contents
- [Features](#features)
- [Architecture](#architecture)
- [Project layout](#project-layout)
- [Prerequisites](#prerequisites)
- [Build](#build)
- [Run](#run)
- [Testing](#testing)
- [Design assets](#design-assets)
- [Contributors](#contributors)

## Features
- Socket server that matches players into games (2–3 players) and manages turns.
- JavaFX GUI client with card selection, worker placement, move/build actions, and undo.
- God powers & limitations (Apollo, Artemis, Athena, Atlas, Demeter, Hephaestus, Minotaur, Pan, Prometheus, Hera, Hestia, Hypnus, Triton, Zeus).
- Decorator-based board model (stacked blocks, domes, workers) and explicit turn/phase/action history for undo.

## Architecture
- **Server core**: `Server` listens on port `30020`, spawns a `ServerThread` per client; `Fetcher` groups players into games; `Handler` coordinates game state via the `Controller`.
- **Game logic**: `Game`, `Turn`, `Phase`, `Action` track state; `Controller` validates moves/builds against powers/limitations; `Executor` mutates state; `Undo` reverts the last phase.
- **Powers & limitations**: `rules/*` implement `Power`; `cards/*` bind IDs to powers.

### Class Diagram
```mermaid
classDiagram
    %% Styling for better visuals
    classDef controller fill:#f9f,stroke:#333,stroke-width:2px;
    classDef entity fill:#e1f5fe,stroke:#0277bd,stroke-width:2px;
    classDef rule fill:#fff9c4,stroke:#fbc02d,stroke-width:2px;

    %% -------------------------
    %% CORE CONTROLLER
    %% -------------------------
    class Controller {
        -Executor executor
        -Game currentGame
        -Undo undo
        +Controller()
        +getCurrentGame() Game
        +setCurrentGame(Game game)
        +moveTo(String username, Point start, Point dest) boolean
        +buildTo(Point point, int blockID) boolean
        +HasWin(String username, Point builder) boolean
        +endTurn()
        +canDoaMovement(String username) boolean
    }
    class Controller:::controller

    %% -------------------------
    %% ENTITIES
    %% -------------------------
    class Player {
        -String userID
        -Card card
        -ArrayList~Limitation~ limitations
        -Point worker1
        -Point worker2
        +Player(String id, String username)
        +setCard(int id)
        +getters()
    }
    class Player:::entity

    class Card {
        +String name
        +String description
        +int id
    }
    class Card:::entity

    %% -------------------------
    %% RULES & LIMITATIONS
    %% -------------------------
    class StandardRule {
        +movement(Spot[][] map, Point start, Point end, Turn turn) List~Action~
        +victoryCondition(Spot[][] map, Point point, Turn turn) List~Action~
        +build(Spot[][] map, Point builder, Point building, Turn turn) List~Action~
    }
    class StandardRule:::rule

    class Limitation {
        <<Interface>>
        +movementLimit(Spot[][] map, Point start, Point end) boolean
        +victoryLimit(Spot[][] map, Point point) boolean
        +buildLimit(Spot[][] map, Point builder, Point building) boolean
    }
    class Limitation:::rule

    class AthenaLimitation {
        -boolean isPermanent
        +movementLimit()
        +victoryLimit()
        +buildLimit()
    }
    class AthenaLimitation:::rule

    class HeraLimitation {
        -boolean isPermanent
        +movementLimit()
        +victoryLimit()
        +buildLimit()
    }
    class HeraLimitation:::rule

    class HypnusLimitation {
        -boolean isPermanent
        +movementLimit()
        +victoryLimit()
        +buildLimit()
    }
    class HypnusLimitation:::rule

    %% -------------------------
    %% RELATIONSHIPS
    %% -------------------------
    %% Controller Relations
    Controller "1" --> "1" Game : manages
    Controller --> Player : interacts with

    %% Player Relations
    Player "1" --> "1" Card : holds
    Player "1" o-- "*" Limitation : subject to

    %% Inheritance / Realization
    AthenaLimitation --|> Limitation
    HeraLimitation --|> Limitation
    HypnusLimitation --|> Limitation

    %% Formatting helpers
    note for Limitation "Defines constraints\napplied to opponents"
```

## Project layout
```
src/main/java/it/polimi/ingsw/nemesi/   # server, controller, model, powers, limitations
src/main/java/it/polimi/ingsw/nemesi/clientGUI/   # JavaFX client
src/main/resources/                     # FXML layouts, card data, images
model/                                  # UML (.mdj) and flowchart PDFs
pom.xml                                 # Maven build (Java 8 target, JavaFX deps)
```

## Prerequisites
- JDK 17 or newer (tested on JDK 21); source/target set to 1.8.
- Maven 3.6+.

## Build
```bash
mvn clean package
```

## Run
Open two terminals in the project root.

**1) Start server (terminal #1, keep running):**
```bash
java -cp target/nemesi-0.0.1-SNAPSHOT.jar it.polimi.ingsw.nemesi.App
```

**2) Start a client (terminal #2):**
```bash
mvn -DskipTests javafx:run
```
Follow the GUI: enter username → choose player count → challenger picks cards → each player selects a card → choose color & place workers → play.  
Launch additional clients in new terminals with the same command to join the same server.

## Testing
```bash
mvn test
```
Note: JavaFX UI tests run headlessly but may emit GTK/JavaFX warnings; they should still pass.

## Design assets
The `model/` folder contains the original design documents:
- `UML.mdj` (StarUML project)
- `ServerFlowChart.pdf`, `CilentFlowChart.pdf`, `slideMVC.pdf`

You can link or attach these in GitHub by keeping them in `model/` (already tracked). In the README, they serve as reference for architecture discussions.

## Contributors
Team NEMESI — Matteo, Mattia, Luca
