# Snake Game Ultimate

**Português (Brasil):** [Leia a documentação completa em português](README.pt-BR.md)

An expanded Snake game built with Java and Swing. The project focuses on object-oriented design, modular game rules, reusable mode contracts, customizable visuals and independent score records.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## Features

- Java Swing desktop interface with keyboard controls and a dedicated session HUD.
- Ten standard game modes and five Konami Code-exclusive modes.
- Chaos can combine up to thirteen compatible standard and exclusive modes; Boss Rush remains a standalone challenge.
- LAN multiplayer supports up to four players with majority mode voting and host tie-break.
- Custom snake skins and visual themes.
- Independent high scores for each mode.
- A modular `GameMode` contract that allows new mechanics to be added without turning the game panel into a collection of mode-specific conditionals.
- Boss Rush combat with four distinct guardians, telegraphed attacks, limited-energy shots, lives and escalating cycles.
- Minefield blast damage that removes both score points and the corresponding number of snake tail segments.

## Standard game modes

| Mode | Description |
|---|---|
| Normal | Classic Snake rules. Collect fruit, grow and avoid collisions. |
| Minefield | Mines appear during the round. In snake identity, one mine appears per regular fruit placement; in hunted-fruit identity, one to five mines appear every ten points. When combined with Run & Gun, each hostile-fruit defeat also creates a random wave of one to five mines. Mine placement avoids walls and selected obstacles, and a triggered mine is fatal to the hunted-fruit player. |
| Portal | Collecting fruit relocates the complete snake to a safe position. |
| Reverse | The player becomes a hunted fruit while AI-controlled snakes pursue them. |
| Progressive Speed | The game gets faster as the score increases. |
| Mirrored Controls | Directional input is mirrored to its opposite direction. |
| Obstacle Maze | Static blocks are placed throughout the board. |
| Wraparound | Leaving one board edge makes the snake re-enter from the opposite edge. |
| Combo | Consecutive fruit collections grant increasing bonus points. |
| Golden Fruit | A bonus fruit appears periodically and grants extra points and growth. |

## Secret modes

Enter the following sequence while the main menu is focused to open the secret selector:

`Up, Up, Down, Down, Left, Right, Left, Right, B, A`

| Mode | Description |
|---|---|
| Chaos | Randomly activates 0 to 13 distinct compatible modes (ten standard plus Run & Gun, Time Attack and Glitch); Boss Rush and nested Chaos are excluded. |
| Run & Gun | Press `Space` to fire at hostile fruit. Fruit opponents evade the player and shoot back. |
| Boss Rush | Defeat four unique guardians using limited-energy shots while dodging telegraphed charges, electric beams, mines and void attacks. The sequence repeats with increased difficulty. |
| Time Attack | Collect as much fruit as possible before the 90-second timer expires. |
| Glitch | Directional controls periodically rotate by a random quarter-turn. |

### Chaos rules

When Chaos is selected, the player chooses an intensity from 0 to 13. Zero activates the base Normal experience; values from 1 to 13 randomly select that many distinct compatible modes from the thirteen-mode pool (the ten standard modes plus Run & Gun, Time Attack and Glitch). Boss Rush and nested Chaos are excluded. If both Normal and Reverse are selected, their relative execution order is randomized independently with a 50/50 chance. The first one in the composition order determines whether the round uses regular food and whether the player is drawn as a snake or as the hunted fruit. If Minefield is selected while Reverse establishes hunted-fruit identity, Minefield spawns one to five random mines at each ten-point milestone; touching one ends the round with MinaExplodiuException.

When Minefield and Run & Gun are both active in Chaos, each hostile fruit destroyed by a player projectile triggers one random wave of one to five mines after the 10-point reward. If Reverse also establishes hunted-fruit identity, Minefield uses its existing ten-point milestone handling for that kill, so the same elimination never creates two waves.

When Golden Fruit is active, its bonus fruit can only appear in a free interior cell: it never spawns on the outer board walls, on the snake, on regular food, or inside an obstacle contributed by another selected mode. When Portal and Obstacle Maze are both active, Portal checks the destination of every segment of the translated snake against the combined obstacle map. It only teleports the snake to a fully free interior area, keeping the whole body clear of walls, obstacles and the replacement fruit.

### Chaos compatibility rules

Chaos can select the ten standard modes and three compatible exclusive modes: Run & Gun, Time Attack and Glitch. It never selects Boss Rush or another Chaos instance. If Normal is ordered before Reverse, Reverse is suppressed completely (including its AI updates and rendering), so the player remains a snake and is not hunted by Reverse enemies. Golden Fruit has an explicit snake-identity rule: whenever Golden Fruit is selected, Reverse is suppressed regardless of selection order, regular food remains available, and the player is never rendered as the hunted fruit. If Reverse is selected without Golden Fruit or Normal taking precedence, the player becomes the hunted fruit and Reverse is active. Run & Gun can coexist with Reverse; its hostile fruit continues aiming at the player target while the Reverse snakes pursue the same target.

### Run & Gun rules

- Use the arrow keys or `W`, `A`, `S`, `D` to move.
- Press `Space` to fire a player projectile in the current movement direction.
- Hostile fruit opponents move to evade the snake and periodically fire aimed projectiles.
- Any two projectiles are removed when they collide in the same cell or cross paths during a movement tick.
- A player projectile destroys a fruit opponent and awards 10 points. An enemy projectile hitting the snake ends the round.

### Boss Rush rules

- Fight four guardians in order: Crimson Hunter, Volt Sentinel, Rift Bomber and Void Sovereign.
- Start with three lives and two energy charges. The energy cap is three charges.
- Press `Space` to fire in the snake's current direction. Each shot consumes one charge; collecting regular fruit restores one charge.
- Bosses have individual health bars and attack patterns. Red charge paths, blue beam lanes, timed purple mines and the Void Sovereign's teleport marker warn the player before attacks resolve.
- Taking damage removes one life and grants a short invulnerability window. Defeating a guardian awards five points, restores up to one life and one energy charge.
- Defeating all four guardians starts a faster cycle with tougher bosses. Completing a cycle grants an additional ten points.

## Controls

- Movement: Arrow keys or `W`, `A`, `S`, `D`.
- Run & Gun firing: `Space`.
- Boss Rush firing: `Space`.
- Restart after a game-over screen: select **Play Again**.

## Multiplayer LAN

The LAN multiplayer subsystem supports up to four players (one host and up to three clients). Players vote for one of four multiplayer rulesets: Classic, Combo, Progressive Speed or Wraparound. Every connected player must vote before the host can start. The most-voted ruleset wins; the host's vote breaks a tie. Each computer loads its own saved snake head/body/outline colors and sends only those RGB values during the lobby handshake. The host runs the authoritative game simulation and broadcasts board snapshots to connected clients. The protocol bounds message sizes and applies a five-second connection/handshake timeout. Reverse, Boss Rush and Run & Gun are intentionally excluded because their current mechanics assume one player entity. The LAN mode has no player authentication or transport encryption and is intended only for trusted local networks.

## Project Structure

The repository is organized by responsibility. The tree below highlights the tracked project directories and the source packages used by the application.

```text
Snake-Game-Ultimate/
├── .github/
│   └── workflows/
│       └── java-ci.yml
├── .classpath
├── .settings/
│   ├── org.eclipse.core.resources.prefs
│   └── org.eclipse.jdt.core.prefs
├── docs/
│   ├── CODE_DOCUMENTATION.md
│   └── PROJECT_AUDIT.md
├── scripts/
│   └── test.sh
├── src/
│   ├── configuracoes/
│   │   └── GameConfig.java
│   ├── configuracoesGerais/
│   │   ├── TemaVisual.java
│   │   └── Temas.java
│   ├── customizacao/
│   │   └── UserSettings.java
│   ├── exceptions/
│   │   ├── BossRushException.java
│   │   ├── CampoMinadoException.java
│   │   ├── ChaosModeException.java
│   │   ├── ComboModeException.java
│   │   ├── CorInvalidaException.java
│   │   ├── CobraPersonalizacaoException.java
│   │   ├── FoodGenerationException.java
│   │   ├── GameInitializationException.java
│   │   ├── GameModeException.java
│   │   ├── GlitchModeException.java
│   │   ├── GoldenFruitException.java
│   │   ├── HighScorePersistenceException.java
│   │   ├── KonamiCodeException.java
│   │   ├── MenuNavigationException.java
│   │   ├── MinaExplodiuException.java
│   │   ├── MirroredControlsException.java
│   │   ├── MultiplayerConnectionException.java
│   │   ├── MultiplayerException.java
│   │   ├── MultiplayerLobbyException.java
│   │   ├── MultiplayerProtocolException.java
│   │   ├── MovementException.java
│   │   ├── NoWallsException.java
│   │   ├── ObstacleModeException.java
│   │   ├── PortalException.java
│   │   ├── ReversoException.java
│   │   ├── RunAndGunException.java
│   │   ├── ScoreException.java
│   │   ├── SnakeCustomizationException.java
│   │   ├── SpeedModeException.java
│   │   ├── StateValidationException.java
│   │   ├── TemaInvalidoException.java
│   │   ├── TemaNaoEncontradoException.java
│   │   ├── TemaNuloException.java
│   │   └── TimeAttackException.java
│   ├── extras/
│   │   └── TelaExtras.java
│   ├── modosDeJogo/
│   │   ├── CampoMinadoCell.java
│   │   ├── CompositeGameMode.java
│   │   ├── GameMode.java
│   │   ├── GameModeContext.java
│   │   ├── GameModeRegistry.java
│   │   ├── GameModeType.java
│   │   ├── ModoBossRush.java
│   │   ├── ModoCaos.java
│   │   ├── ModoCampoMinado.java
│   │   ├── ModoCombo.java
│   │   ├── ModoContrarrelogio.java
│   │   ├── ModoEspelho.java
│   │   ├── ModoFrutaDourada.java
│   │   ├── ModoGlitch.java
│   │   ├── ModoObstaculos.java
│   │   ├── ModoPadrao.java
│   │   ├── ModoPortal.java
│   │   ├── ModoReverso.java
│   │   ├── ModoRunGun.java
│   │   ├── ModoSemParedes.java
│   │   └── ModoVelocidade.java
│   ├── multiplayer/
│   │   ├── LanClient.java
│   │   ├── LanServer.java
│   │   ├── MultiplayerGamePanel.java
│   │   ├── MultiplayerLobbyPanel.java
│   │   ├── MultiplayerMenuPanel.java
│   │   ├── MultiplayerProfile.java
│   │   └── MultiplayerRuleset.java
│   ├── personalizacaoCobra/
│   │   ├── SkinType.java
│   │   ├── SnakeCustomizer.java
│   │   ├── SnakeSkin.java
│   │   └── SnakeSkinManager.java
│   ├── pontuacao/
│   │   └── ScoreManager.java
│   ├── sistemaDeMovimentacaoGeral/
│   │   ├── Direction.java
│   │   └── Snake.java
│   ├── tela/
│   │   ├── GameOverScreen.java
│   │   ├── GamePanel.java
│   │   ├── Main.java
│   │   ├── MenuInicial.java
│   │   ├── TelaConfiguracaoMapa.java
│   │   ├── TelaPersonalizacaoCobra.java
│   │   ├── TelaSelecaoModoJogo.java
│   │   └── TelaSelecaoTema.java
│   └── module-info.java
├── tests/
│   └── ModeSystemSmokeTest.java
├── .gitignore
├── .project
├── LICENSE
└── README.md
```

### Directory responsibilities

| Directory | Responsibility |
|---|---|
| `src/configuracoes` | Board dimensions, cell size and base game timing. |
| `src/configuracoesGerais` | Visual theme definitions and presets. |
| `src/customizacao` | Persistent player preferences. |
| `src/exceptions` | Dedicated exceptions for gameplay, validation, persistence and multiplayer. |
| `src/extras` | Access to the Konami-exclusive game modes. |
| `src/modosDeJogo` | Standard and secret modes, shared mode contracts, registry and composition. |
| `src/multiplayer` | LAN host/client networking, lobby, rulesets and multiplayer interface. |
| `src/personalizacaoCobra` | Snake skins, customization and appearance persistence. |
| `src/pontuacao` | Score tracking and per-mode record persistence. |
| `src/sistemaDeMovimentacaoGeral` | Snake movement, direction and body state. |
| `src/tela` | Main application screens and shared gameplay interface. |
| `tests` | Dependency-free smoke tests for core mechanics and mode behavior. |
| `docs` | Technical documentation and architecture reference. |
| `scripts` | Build and test helper scripts. |
| `.github/workflows` | GitHub Actions automation for Java 17 compilation and smoke tests. |

## Architecture

The project uses object-oriented composition and polymorphism:

- `GameMode` defines the common lifecycle and optional capabilities of a mode.
- `GameModeContext` exposes round state to mode implementations without coupling them to Swing components.
- `GameModeRegistry` is the single catalog for standard and secret modes.
- `CompositeGameMode` coordinates multiple modes in one round.
- `ModoCaos` builds a randomized composite from thirteen compatible candidates: the ten standard modes plus Run & Gun, Time Attack and Glitch; Boss Rush and nested Chaos are excluded.
- `GamePanel` owns the shared movement loop, common collisions, food placement, rendering and score display. Mode-specific rules remain inside mode classes.
- `Snake` owns body movement, growth, shrinking, wraparound movement and teleportation.
- `multiplayer.LanServer` owns the authoritative TCP match, validates player input and resolves majority votes with host tie-break.
- `multiplayer.LanClient` handles the line-based LAN protocol; `MultiplayerGamePanel` renders server snapshots without Java object deserialization.
- Multiplayer transport, protocol and lobby failures use dedicated exception types under `exceptions`.
- `ScoreManager` stores one record per stable mode identifier.
- Dedicated mode exceptions inherit from `GameModeException`, allowing precise diagnostics while preserving the shared game-over recovery path.

See [Code Documentation](docs/CODE_DOCUMENTATION.md) for package responsibilities, class details and the game-tick lifecycle.

## Score storage

Each mode has its own record file under:

`~/.snakeultimate/scores/<mode-id>.score`

The Normal mode imports the old `~/.snake_highscore` value when no new Normal record exists, so a previous classic-mode record is preserved. Chaos has its own record, separate from the ten standard modes.

## Requirements

- JDK 17 or newer.
- Any Java IDE is supported. Eclipse project metadata is included.
- No third-party libraries are required; the interface uses Java Swing.

## Build and run

From the project root on macOS/Linux:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out tela.Main
```

On Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out tela.Main
```

In Eclipse, import the folder as an existing Java project, select a JDK 17+ runtime and run `tela.Main`.

## Run the smoke tests

The project includes a dependency-free smoke test:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
javac -encoding UTF-8 -cp out -d out tests/ModeSystemSmokeTest.java
java -ea -Djava.awt.headless=true -cp out ModeSystemSmokeTest
```

The tests verify the mode catalog sizes, Chaos composition and 50/50 precedence, strict 0–13 Chaos intensity validation, snake body continuity and shrinking, independent score files, Minefield blast damage, Run & Gun projectile behavior and Minefield waves after hostile-fruit defeats, Boss Rush energy, shooting, boss defeat, encounter progression and damage protection, Golden Fruit and Minefield wall/obstacle avoidance, fruit-identity Minefield score milestones and fatal explosion handling, Portal teleportation around combined-mode obstacles, and the dedicated exception contract for all eleven new modes.

GitHub Actions runs this same script for pushes and pull requests targeting `main`. The workflow uses JDK 17 and has a bounded job timeout.

## Known limitations

- The multiplayer integration tests use loopback sockets. They validate local protocol behavior, but do not replace testing across separate computers, Wi-Fi access points, routers or host firewalls.
- GitHub Actions compiles and tests the application in headless mode. Swing screens, scaling, focus and visual layout still require a manual desktop-session review.
- LAN connections are not authenticated or encrypted. Do not expose the multiplayer port to untrusted networks or the public internet.

## Project status

**Version 1.0.0 — Completed / Maintenance Mode**

Core gameplay, the Swing interface and LAN multiplayer have completed manual validation. The final LAN regression checklist passed all 14 checks on 2026-12-02, covering player capacity, synchronization, host configuration, disconnect/reconnect, protocol limits and connection timeouts. The Java 17 CI workflow also compiles the project and passes the automated smoke-test suite.

The project is feature-complete and will remain in maintenance mode. Future changes should be limited to verified bug fixes, compatibility updates or security improvements. No new gameplay features are planned.

The executable package and release notes are available from the [GitHub Releases page](https://github.com/LuizMiguelRodriguesdaSilvaAlves/Snake-Game-Ultimate/releases/latest).

## License

This project is licensed under the [MIT License](LICENSE). You may use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the project, provided that the copyright and permission notice are included in all copies or substantial portions. See the [LICENSE](LICENSE) file for the complete terms.
