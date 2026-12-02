# Project Audit

**Audit date:** 2026-12-02  
**Repository:** `LuizMiguelRodriguesdaSilvaAlves/Snake-Game-Ultimate`  
**Baseline snapshot:** `b9164e7260dfc01e413f6a9619d0a5eff0a37642`  
**Scope:** source tree, Chaos mode behavior, documentation, build/test workflow, score persistence, and LAN protocol.

This audit was performed through source inspection and GitHub Actions verification. It is a maintenance review, not a claim of exhaustive formal verification.

## Findings and changes

| Area | Finding | Action |
|---|---|---|
| Chaos rules | The implementation and UI supported 0–13, while parts of the README and technical guide still described 0–10. | Standardized the documented contract to 0–13, matching the thirteen eligible candidates and existing tests. |
| Project tree | The README omitted tracked Eclipse metadata, the Java module descriptor and the GitHub Actions workflow. | Updated the tree to reflect the tracked project layout and included this audit record. |
| Technical guide | Section numbering was duplicated and later sections were misnumbered. | Renumbered the guide sequentially. |
| CI | A Java 17 GitHub Actions workflow already existed; the job had no explicit timeout. | Preserved the existing workflow and added a five-minute job timeout. |
| LAN input | Server and client used unbounded line reads for the text protocol. | Added a 256-character client-frame limit and a 65,536-character server-frame limit. Oversized frames terminate the connection. |
| LAN connections | Client connection establishment had no timeout; incomplete server handshakes could retain a peer slot. | Added a five-second client connect timeout and five-second server handshake timeout. Established idle sessions do not inherit the handshake timeout. |
| LAN lobby state | A socket accepted just before match start could complete its handshake after the countdown began. | Re-check the lobby/match state inside the synchronized handshake path and reject late joins. |
| LAN profile | Sanitization could turn a non-empty input into an empty player name. | Strip control/protocol delimiter characters, then validate the sanitized name. |
| LAN resources | A failed client handshake could leave a partially opened socket. | Close the partially established socket on I/O or runtime failure. |
| Test coverage | Existing tests covered a two-client loopback match but not the four-player capacity boundary or oversized input. | Added loopback checks for four accepted clients, rejection of a fifth, oversized frames, empty sanitized names and invalid client ports. |

## Current automated verification

The repository's GitHub Actions workflow compiles with JDK 17 and runs `scripts/test.sh` on pushes and pull requests targeting `main`.

The smoke-test suite now includes an additional LAN capacity/input-boundary test alongside the existing gameplay, Chaos, persistence and LAN handshake/voting/snapshot/restart checks. The workflow result for the final audit commit is recorded in the GitHub Actions run linked from the repository's commit history.

## Manual validation completed

On 2026-12-02, the maintainer confirmed that the desktop interface and LAN multiplayer had already been tested manually. A final LAN regression checklist was then completed successfully, with all 14 checks marked OK.

The multiplayer checklist covered:
- Connection of the second, third and fourth players, and rejection of a fifth player.
- Match synchronization, host-selected map and fruit color, scoring and gameplay events.
- Normal match shutdown, client disconnect/reconnect and creation of a new room.
- Player-name sanitization, invalid-port rejection, handshake timeout, oversized-message rejection and rejection of joins after match start.

The maintainer reported that the game was working correctly after these checks. This manual validation complements, rather than replaces, the automated Java 17 CI and smoke tests.

## Security boundary

The LAN protocol is not authenticated and does not encrypt traffic. The host-authoritative design and bounded input reduce accidental/protocol abuse, but they do not make the game safe for untrusted networks. Use multiplayer only on a trusted local network.

## Audit disposition

The identified documentation inconsistencies and LAN input/connection issues were corrected. Automated verification passes through GitHub Actions, and the maintainer has now reported successful manual validation of the Swing interface and all 14 final LAN regression checks. The project is considered feature-complete and ready for its `v1.0.0` release. The LAN security boundary described above remains a deliberate limitation and must be respected.
