#!/bin/sh
# ------------------------------------------------------------------
#  Launch the built Salem client (Linux).
#  Requires a Java 8 runtime (JAVA_HOME or java on PATH).
#  Works both from the repo root (jars in build/) and from a flat
#  distribution bundle (jars next to this script).
# ------------------------------------------------------------------
cd "$(dirname "$0")" || exit 1
[ -d build ] && cd build
exec java -Xmx1024m -XX:-UseGCOverheadLimit -jar lsalem.jar -d -U http://game.salemthegame.com/res/ game.salemthegame.com