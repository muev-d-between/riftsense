# Overlay device test checklist

Run this before tagging `v1.0.0`, after installing a release APK built from the same commit.

## Devices

| Device family | Android | Required checks |
|---|---|---|
| Samsung (One UI) | 13–15 | overlay over game, Game Booster, battery |
| Xiaomi / Redmi / POCO (HyperOS/MIUI) | 13–15 | pop-up window permission, autostart |
| Oppo / Realme / OnePlus (ColorOS) | 13–15 | floating window permission |
| Google Pixel / stock | 14–16 | baseline |
| Low-end device (≤ 4 GB RAM) | any | performance, FPS, memory |

## Per device

1. Install the APK and open **Overlay setup**. Grant display-over-other-apps and notifications.
2. Tap **Test overlay**; confirm the 56dp bubble appears and the notification shows Stop/Hide.
3. Drag the bubble to each edge; confirm it snaps and keeps the position after closing and reopening.
4. Drag the bubble to the close target; confirm the service stops cleanly.
5. Tap the bubble; confirm the panel opens on the opposite side and fits within safe insets.
6. Switch all four tabs (Draft/Picks/Build/Matchup); confirm text is readable and RTL is correct in Arabic.
7. Tap a slot, search a champion, pick it, and close the picker. Confirm the keyboard opens/closes cleanly.
8. Tap outside the panel; confirm it collapses to the bubble and the draft state is kept.
9. Press **New game**; confirm the board resets.
10. Open Wild Rift; confirm the bubble stays above the game and touches outside the bubble/panel reach the game.
11. Play one full match with the bubble idle; confirm no visible FPS drop, no touch blocking, no crash.
12. Switch apps and rotate once; confirm the bubble stays inside safe insets.
13. Revoke overlay permission while running; confirm the service stops without a crash and the app offers setup again.
14. Change system language to Arabic; confirm the overlay follows it without clipped text.

## Emulator/fake-game harness

The debug `:tools:fakegame` app provides a fullscreen landscape animation, FPS counter, and four touch counters. Use it before the real-game pass:

- bubble and panel above the fake game;
- outside touches increase the counters;
- panel open < 150 ms;
- bubble idle FPS comparable with the overlay stopped;
- rotation and app-switch survival;
- process kill / permission revoke recovery.
