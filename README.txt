SALEM CUSTOM CLIENT (enhancements build)
========================================

WHAT'S NEW IN THIS BUILD (client-v0.5)
--------------------------------------
- **Slim download (~9 MB instead of ~169 MB).** The big game resource files
  (salem-res.jar, builtin-res.jar — together ~159 MB) are no longer shipped
  inside the zip. The launcher now finds them on your machine, and downloads
  them from the game's own server the first time if needed. Same game files,
  official source, no re-hosting.
- **Crop Stage Text fix (from client-v0.4):** farm fields now show their
  growth-stage number. The console prints one `[CROPSTAGE]` line per crop-like
  object — copy those lines if a number is ever missing.
- Madness status badge (comedy mask) over characters — unchanged since v0.2.

HOW THE LAUNCHER FINDS THE GAME FILES
-------------------------------------
When you start run.bat (Windows) or run.sh (Linux/macOS), it looks for
salem-res.jar and builtin-res.jar in this order:

  1. Your official Salem install  (%USERPROFILE%\Salem\bin on Windows,
     ~/Salem/bin on Linux/macOS). If the official launcher is installed,
     nothing is downloaded — the launcher uses those files directly.
  2. The local cache (%USERPROFILE%\Salem\gameres on Windows,
     ~/Salem/gameres on Linux/macOS). Used on every run after the first.
  3. If neither exists, both files are downloaded ONCE from the game server
     (http://game.salemthegame.com/java/) into the cache folder (~159 MB,
     one-time), then used.

Your settings, key binds, and saved windows live in the Salem folder in your
home directory (salem.cfg, etc.) and are untouched by any of this — upgrading
this build keeps your settings.

TO REFRESH THE GAME RESOURCES
-----------------------------
If the official Salem launcher is installed, just run it — its files are used
automatically. Otherwise, delete the gameres folder (Salem\gameres) and start
the client again to re-download the current files.

WHAT YOU NEED
-------------
- Java 8 (64-bit recommended): https://adoptium.net/temurin/releases/?version=8
- A game account.

RUNNING
-------
Windows: unzip, double-click run.bat.
Linux:   unzip, ./run.sh (chmod +x run.sh once if needed).

The client writes its config and error logs to the Salem folder in your home
directory. If something crashes, check Salem/error_*.log and Salem/logs/.

NOTES
-----
- Unofficial, fan-made client based on DonnEssime/Custom-Salem (LGPL). It does
  not modify anything on the game's servers.
- The game's art and data files belong to their owners and are NOT included in
  this zip — the launcher fetches them from the official game server on first
  use, or reuses your official installation's files.