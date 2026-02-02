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
- **Powers & limitations**: `rules/*` implement `Power`; `cards/*` bind IDs to powers; `limitations/*` enforce temporary or permanent constraints.
- **Client**: JavaFX front-end (`clientGUI/*`) consumes messages, renders the board from FXML layouts in `src/main/resources`.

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
