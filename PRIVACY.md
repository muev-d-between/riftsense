# RiftSense privacy

RiftSense is a local-first fan project. It has no account, no analytics, no ads,
no Riot account connection, and no Google Play Services dependency.

## What the app sends

- **Data downloads:** the app fetches the published RiftSense JSON snapshot from
  its configured static host. The host receives ordinary HTTP request metadata
  (such as IP address and user agent) like any static website.
- **Update check:** at most once per day, the app asks the public GitHub
  Releases API for the latest RiftSense release. GitHub receives ordinary HTTP
  request metadata such as IP address and user agent. No draft, settings, or
  device identifier is sent.
- **Optional GitHub reports:** when you tap **Report a problem** or **Report
  crash on GitHub**, the app opens a pre-filled GitHub issue in your browser.
  Nothing is submitted until you review and press Submit on GitHub.
- **Optional game launch:** **Launch Wild Rift** asks Android to open the game.
  RiftSense does not receive game data from that launch.

## What the app does not do

- It does not read game memory, game network traffic, process state, or the
  screen.
- It does not automate game input, picks, or any other game action.
- It does not collect analytics, advertising identifiers, contacts, location,
  or personal information.
- It does not upload your draft, champion pool, or settings. Those stay on the
  device.

## Stored on the device

- The bundled/downloaded data snapshot.
- Settings, app language, champion pool, overlay position, the last update
  check time, and the most recent crash log.
- These are removed by **Settings → Reset all data**, except the bundled
  snapshot that ships with the app.

## Live scan (optional)

When you turn on **Live scan**, RiftSense asks Android for screen-capture
consent and reads the champion-select screen on the device. Frames are
processed in memory, are not uploaded, and are not saved. The scan stops when
you turn it off, when the overlay panel is open, and when the screen is off.
No game memory, network traffic, process state, or input is accessed.

## Crash logs

Crash logs are written only to the app's private files directory. They contain
the app version, Android version, device manufacturer/model, and stack trace.
They are not sent anywhere automatically. The Settings screen lets you copy the
last crash log or place it into a GitHub issue that you review yourself.

## Contact

Open an issue in the project repository for privacy questions or removal
requests. Riot Games' names, characters, and game assets remain the property of
Riot Games.
