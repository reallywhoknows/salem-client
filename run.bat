@echo off
rem ---------------------------------------------------------------
rem  Launch the built Salem client (Windows).
rem  Requires a Java 8 (64-bit recommended) runtime on PATH or in
rem  JAVA_HOME. The client also runs on newer JVMs, but it was
rem  developed and tested against Java 8.
rem
rem  Works both from the repo root (jars in build\) and from a flat
rem  distribution bundle (jars next to this script).
rem ---------------------------------------------------------------
cd /d "%~dp0"
if exist build cd build
java -Xmx1024m -XX:-UseGCOverheadLimit -jar lsalem.jar -d -U http://game.salemthegame.com/res/ game.salemthegame.com