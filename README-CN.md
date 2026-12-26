# FGA CN cloud-phone build

Modified build of [Fate/Grand Automata](https://github.com/Fate-Grand-Automata/FGA) (MIT) for the
CN server on cloud phones. Based on upstream tag `v3101` (commit `dab8df3`).

## Changes vs upstream v3101

1. **CN support-list force refresh** — the CN support list is static; refresh it on every support
   selection so a stale list cannot crash the run (`SupportSelectionLoop`, regression test).
2. **CN battle-entry stall recovery** — the CN client can leave the battle-loading screen waiting
   until tapped; tap the centre to push it through (`BattleEntryStallRecovery`, regression test).
3. **Periodic CN game restart (every 100 runs)** — long sessions grow the game's memory until the
   cloud phone kills every process (~run 200). At run 100/200/… while a battle is in progress, FGA
   sends the game to the background, reaps its process (`KILL_BACKGROUND_PROCESSES`, no root/ADB)
   and relaunches it, then taps through title/loading and the resume-battle dialog (进入) to continue
   the same run (`PeriodicRestart`, `GameRestart`, `GameRestarter`, regression test).

## Install

Download the APK from the Releases page. This is a **CI/debug-signed** build with applicationId
`io.github.fate_grand_automata.debug`, so it installs **alongside** the official FGA rather than
replacing it. Enable its accessibility service and pick the CN server.

## License

Upstream FGA is MIT (see `LICENSE`). These modifications are provided under the same MIT license.
