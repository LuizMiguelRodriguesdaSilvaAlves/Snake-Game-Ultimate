# Snake Game Ultimate v1.0.0

The first stable release of Snake Game Ultimate.

## Highlights

- Ten standard game modes and five Konami Code-exclusive modes.
- Chaos mode with thirteen compatible candidates and documented precedence rules.
- Boss Rush with four guardians, individual health, lives, energy and escalating cycles.
- Custom snake skins, visual themes and independent high-score records.
- LAN multiplayer for up to four players, with majority voting, host tie-break and host-authoritative match state.
- Bounded LAN protocol input, connection/handshake timeouts and rejection of late joins.

## Validation

- Java 17 compilation and automated smoke tests run through GitHub Actions.
- Desktop interface manually validated by the maintainer.
- LAN multiplayer manually validated on separate computers.
- Final multiplayer regression checklist: **14 of 14 checks passed on 2026-12-02**, including player capacity, synchronization, host configuration, scoring/events, shutdown, reconnect, new-room creation and protocol input boundaries.

## Requirements

- Java Development Kit (JDK) 17 or newer.
- No third-party Java dependencies.
- Windows, Linux or macOS with a graphical desktop environment for the Swing application.

The release ZIP contains the executable JAR, source code, documentation, license and launch scripts.

## Security note

LAN multiplayer does not provide player authentication or transport encryption. Use it only on trusted local networks; do not expose its port to untrusted networks or the public internet.

## Maintenance status

The project is feature-complete and enters maintenance mode. Future changes should focus on verified bug fixes, compatibility updates and security improvements rather than new gameplay features.
