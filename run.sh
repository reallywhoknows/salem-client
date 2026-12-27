#!/bin/sh
# ------------------------------------------------------------------
#  Launch the built Salem client (Linux).
#  Requires a Java 8 runtime (JAVA_HOME or java on PATH).
#  Build first with Ant (see BUILDING.md) so that build/lsalem.jar
#  and its dependency jars exist next to this script.
# ------------------------------------------------------------------
cd "$(dirname "$0")/build" || exit 1
exec java -Xmx1024m -XX:-UseGCOverheadLimit -jar lsalem.jar -d -U http://game.salemthegame.com/res/ game.salemthegame.com