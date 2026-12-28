#!/bin/sh
# ------------------------------------------------------------------
#  Launch the Salem client (Linux/macOS) — slim bundle.
#
#  Game resource files are NOT shipped with this bundle. They are
#  resolved, in order:
#    1. the official Salem install   ($HOME/Salem/bin)
#    2. the local cache              ($HOME/Salem/gameres)
#    3. downloaded once from the game server (one-time, ~159 MB)
#
#  Requires a Java 8 runtime (java on PATH or JAVA_HOME).
# ------------------------------------------------------------------
set -e
cd "$(dirname "$0")" || exit 1
if [ ! -f lsalem.jar ] && [ -d build ]; then cd build || exit 1; fi

RES_SERVER="http://game.salemthegame.com/java"
OFFICIAL="$HOME/Salem/bin"
CACHE="$HOME/Salem/gameres"

if ! command -v java >/dev/null 2>&1; then
    echo "Java was not found on PATH. Install Java 8 (64-bit recommended):"
    echo "  https://adoptium.net/temurin/releases/?version=8"
    echo "Then run this script again."
    exit 1
fi

have_pair() { [ -f "$1/salem-res.jar" ] && [ -f "$1/builtin-res.jar" ]; }

RESJAR=""; BUILTINJAR=""
if have_pair "$OFFICIAL"; then
    RESJAR="$OFFICIAL/salem-res.jar"
    BUILTINJAR="$OFFICIAL/builtin-res.jar"
    echo "Using game files from the official Salem install."
else
    if ! have_pair "$CACHE"; then
        echo "Game resources not found locally - downloading once (~159 MB)."
        echo "This only happens on the first run; files are cached in $CACHE"
        mkdir -p "$CACHE" || { echo "Could not create $CACHE"; exit 1; }
        for f in salem-res.jar builtin-res.jar; do
            if command -v curl >/dev/null 2>&1; then
                curl -fL --progress-bar -o "$CACHE/$f.part" "$RES_SERVER/$f" || { echo "Download failed for $f"; exit 1; }
            elif command -v wget >/dev/null 2>&1; then
                wget -O "$CACHE/$f.part" "$RES_SERVER/$f" || { echo "Download failed for $f"; exit 1; }
            else
                echo "Neither curl nor wget found - cannot download game resources."
                echo "Install the official Salem launcher once, or install curl, then retry."
                exit 1
            fi
            mv "$CACHE/$f.part" "$CACHE/$f"
        done
        echo "Download complete."
    fi
    RESJAR="$CACHE/salem-res.jar"
    BUILTINJAR="$CACHE/builtin-res.jar"
    echo "Using cached game resources from $CACHE"
fi

# JOGL/gluegen pick the natives jar matching this OS/architecture
# from the classpath; ship all of them and let the loader choose.
NATIVES=""
for j in jogl-all-natives-*.jar gluegen-rt-natives-*.jar; do
    [ -f "$j" ] && NATIVES="$NATIVES:$j"
done

exec java -Xmx1024m -XX:-UseGCOverheadLimit \
    -cp "lsalem.jar:lclient-res.jar:jogl-all.jar:gluegen-rt.jar$NATIVES:$RESJAR:$BUILTINJAR" \
    haven.MainFrame -d -U http://game.salemthegame.com/res/ game.salemthegame.com