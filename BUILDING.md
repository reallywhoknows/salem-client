# Building & Running the Client

This is our working branch of the Custom Salem client (based on
`DonnEssime/Custom-Salem`, itself a fork of `EnderWiggin/Custom-Salem`).
It builds the Java client for the Salem MMO (salemthegame.com).

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | **8** | The build compiles with `source/target 1.8`; the client is developed and tested against Java 8 (Temurin works). Newer JDKs work too if you point `boot-classpath` in `build.properties` at an appropriate `rt.jar`/`ct.sym` setup, but Java 8 is the zero-friction path. |
| Apache Ant | 1.10.x | Any recent Ant. |
| git | any | For the `buildinfo` stamp. |
| Network | — | The `res-jar` target downloads `salem-res.jar` (~162 MB of game content, signed by the server) and `builtin-res.jar` from `http://game.salemthegame.com/java/`. |

No other dependencies: all compile-time libraries (JOGL 1.x, gluegen,
jogg/jorbis, jglob, gson, guava) are committed under `lib/`.

## Build

```sh
ant            # default target: compile + package + fetch game resources
```

Output lands in `build/`:

| File | What it is |
|---|---|
| `lsalem.jar` | The client itself (Main-Class `haven.MainFrame`). |
| `lclient-res.jar` | Client resources compiled from `resources/src` by `LayerUtil.jar`. |
| `salem-res.jar`, `builtin-res.jar` | Game content, downloaded on first build (cached afterwards; delete to force re-fetch). |
| `jogl-all.jar`, `gluegen-rt.jar` | JOGL runtime. |
| `*-natives-*.jar` | JOGL/gluegen native libraries for all platforms (see below). |

`ant clean` removes compiled output but keeps the downloaded resource jars.

### The natives gotcha (why `build.xml` was patched)

JOGL's `JNILibLoaderBase` extracts native libraries from a file named
`<base>-natives-<os>-<arch>.jar` that must sit **next to** the jar that owns
the class (e.g. `gluegen-rt-natives-linux-amd64.jar` beside `gluegen-rt.jar`).
It does *not* search `java.library.path` or the classpath for them. Upstream's
`jars` target never copied the natives into `build/`, so a stock build dies at
startup with:

```
java.lang.UnsatisfiedLinkError: Can't load library: .../build/libgluegen-rt.so
```

Our `jars` target now copies everything from `lib/jogl-natives/` into `build/`,
so the build output is runnable on Windows and Linux alike. Keep it that way.

## Run

```sh
./run.sh        # Linux
run.bat         # Windows (double-click or from cmd)
ant run         # from a dev shell (same thing, via Ant)
```

All three launch:

```
java -Xmx1024m -XX:-UseGCOverheadLimit -jar lsalem.jar -d -U http://game.salemthegame.com/res/ game.salemthegame.com
```

* `-d` enables the debug overlay (FPS/GL stats, bottom-left). Drop it for a
  clean screen.
* `-U <url>` sets the resource-update URL; the trailing argument is the server
  host (`game.salemthegame.com`, "New Haven").
* `-Xmx1024m` matters: the client indexes a large resource tree (see the
  "Client requires much more memory these days" commit upstream).

First launch writes `~/Salem/` (config `salem.cfg`, `changelog.txt`, cache,
error logs). On the first run after a version change a Changelog window pops
up; close it with its × button.

### Headless/Linux servers (optional)

The client needs an X display. On a headless box you can test it under Xvfb:

```sh
Xvfb :99 -screen 0 1280x800x24 &
DISPLAY=:99 LIBGL_ALWAYS_SOFTWARE=1 ./run.sh
```

(`LIBGL_ALWAYS_SOFTWARE=1` makes Mesa provide GL via llvmpipe; slow, ~20 FPS
at login, but enough to verify the client works.)

## Known quirks

* **`later.txt`**: `haven.Translate` tries to read `later.txt` from the
  working directory at startup. The file doesn't exist in a fresh checkout,
  so a `FileNotFoundException` is caught, printed to `~/Salem/error_0.log`,
  and ignored. Harmless, but it dirties the error log on every launch.
* **Error reporting**: crashes pop the client's own error dialog and write
  `~/Salem/error.html` + rolling `~/Salem/error_*.log` — check those first
  when something breaks.
* **Plugins**: client plugins (e.g. Kae's Plugins: radar-plus, qol) live in
  `~/Salem/Plugins/*.jar` and are picked up automatically.
* **Signing**: the official server distribution signs `salem-res.jar`
  (META-INF/HAVEN.RSA); our `lsalem.jar` is *not* signed, which is fine for
  local play.

## Branch notes

Our work happens on the `enhancements` branch (base: upstream `master`,
commit `4cd8b0f`). To push to your own remote:

```sh
git remote add origin <your-fork-url>
git push -u origin enhancements
```