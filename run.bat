@echo off
setlocal EnableDelayedExpansion
rem ---------------------------------------------------------------
rem  Launch the Salem client (Windows) - slim bundle.
rem
rem  Game resource files are NOT shipped with this bundle. They are
rem  resolved, in order:
rem    1. the official Salem install   (%%USERPROFILE%%\Salem\bin)
rem    2. the local cache              (%%USERPROFILE%%\Salem\gameres)
rem    3. downloaded once from the game server (one-time, ~159 MB)
rem
rem  Requires a Java 8 (64-bit recommended) runtime on PATH or in
rem  JAVA_HOME.
rem ---------------------------------------------------------------
cd /d "%~dp0"
if not exist lsalem.jar if exist build\lsalem.jar cd build

set "RES_SERVER=http://game.salemthegame.com/java"
set "OFFICIAL=%USERPROFILE%\Salem\bin"
set "CACHE=%USERPROFILE%\Salem\gameres"

where java >nul 2>nul
if errorlevel 1 (
    echo Java was not found on PATH. Install Java 8 ^(64-bit recommended^):
    echo   https://adoptium.net/temurin/releases/?version=8
    echo Then run this script again.
    pause
    exit /b 1
)

set "RESJAR="
set "BUILTINJAR="
if exist "%OFFICIAL%\salem-res.jar" if exist "%OFFICIAL%\builtin-res.jar" (
    set "RESJAR=%OFFICIAL%\salem-res.jar"
    set "BUILTINJAR=%OFFICIAL%\builtin-res.jar"
    echo Using game files from the official Salem install.
    goto found
)

if not exist "%CACHE%\salem-res.jar" (
    echo Game resources not found locally - downloading once ^(about 159 MB^).
    echo This only happens on the first run; files are cached in:
    echo   %CACHE%
    if not exist "%CACHE%" mkdir "%CACHE%"
    call :download "%RES_SERVER%/salem-res.jar" "%CACHE%\salem-res.jar"
    if errorlevel 1 goto dlfail
    call :download "%RES_SERVER%/builtin-res.jar" "%CACHE%\builtin-res.jar"
    if errorlevel 1 goto dlfail
    echo Download complete.
)
if not exist "%CACHE%\builtin-res.jar" (
    echo builtin-res.jar missing from cache - downloading it now.
    call :download "%RES_SERVER%/builtin-res.jar" "%CACHE%\builtin-res.jar"
    if errorlevel 1 goto dlfail
)
set "RESJAR=%CACHE%\salem-res.jar"
set "BUILTINJAR=%CACHE%\builtin-res.jar"
echo Using cached game resources from %CACHE%

:found
rem JOGL/gluegen pick the natives jar matching this OS/architecture
rem from the classpath; ship them all and let the loader choose.
set "NATIVES="
for %%J in (jogl-all-natives-*.jar gluegen-rt-natives-*.jar) do set "NATIVES=!NATIVES!;%%J"

java -Xmx1024m -XX:-UseGCOverheadLimit -cp "lsalem.jar;lclient-res.jar;jogl-all.jar;gluegen-rt.jar!NATIVES!;%RESJAR%;%BUILTINJAR%" haven.MainFrame -d -U http://game.salemthegame.com/res/ game.salemthegame.com
goto end

:dlfail
echo.
echo Could not download the game resources. Check your internet connection and
echo run this script again. Alternatively, install the official Salem launcher
echo once - its files in %%USERPROFILE%%\Salem\bin are used automatically.
pause
exit /b 1

:end
endlocal
exit /b 0

:download
rem  %1 = URL, %2 = destination path. Atomic: writes .part, then moves.
where curl >nul 2>nul
if errorlevel 1 goto dl_ps
curl -fL --progress-bar -o "%~2.part" "%~1"
if errorlevel 1 exit /b 1
goto dl_ok
:dl_ps
powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; try { Invoke-WebRequest -Uri '%~1' -OutFile '%~2.part' -UseBasicParsing } catch { exit 1 }"
if errorlevel 1 exit /b 1
:dl_ok
if not exist "%~2.part" exit /b 1
move /y "%~2.part" "%~2" >nul
exit /b 0