@echo off
chcp 65001 >nul
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"
set "MAZE_JDK="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "MAZE_JDK=%JAVA_HOME%\bin"
if not defined MAZE_JDK for /d %%D in ("%ProgramFiles%\Java\jdk-*") do if exist "%%~D\bin\javac.exe" set "MAZE_JDK=%%~D\bin"
if defined MAZE_JDK (
    set "MAZE_JAVAC=!MAZE_JDK!\javac.exe"
    set "MAZE_JAVA=!MAZE_JDK!\java.exe"
    set "MAZE_JAVAW=!MAZE_JDK!\javaw.exe"
) else (
    set "MAZE_JAVAC=javac"
    set "MAZE_JAVA=java"
    set "MAZE_JAVAW=javaw"
)
if not exist build mkdir build
> build\fontes.txt (
    for /r src %%F in (*.java) do (
        set "MAZE_FONTE=%%~fF"
        echo "!MAZE_FONTE:\=/!"
    )
    for /r demo %%F in (*.java) do (
        set "MAZE_FONTE=%%~fF"
        echo "!MAZE_FONTE:\=/!"
    )
    if exist app (
        for /r app %%F in (*.java) do (
            set "MAZE_FONTE=%%~fF"
            echo "!MAZE_FONTE:\=/!"
        )
    )
    if exist tests (
        for /r tests %%F in (*.java) do (
            set "MAZE_FONTE=%%~fF"
            echo "!MAZE_FONTE:\=/!"
        )
    )
)
"!MAZE_JAVAC!" --release 17 -encoding UTF-8 -d build @build\fontes.txt
if errorlevel 1 (
    echo Nao foi possivel compilar. Confira os erros acima. O projeto requer JDK 17 ou superior.
    exit /b 1
)
if /I "%~1"=="--test" (
    if not exist tests\br\edu\unb\mazerunner\testes\TestesGabriel.java (
        echo A suite de testes ainda nao esta presente nesta revisao.
        exit /b 1
    )
    "!MAZE_JAVA!" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -cp build br.edu.unb.mazerunner.testes.TestesGabriel
    if errorlevel 1 exit /b 1
    echo.
    "!MAZE_JAVA!" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -cp build br.edu.unb.mazerunner.testes.TestesMaria
    exit /b !errorlevel!
)
if /I "%~1"=="--previa" (
    start "" "!MAZE_JAVAW!" -cp build br.edu.unb.mazerunner.demo.PreviaLocal
    exit /b 0
)
start "" "!MAZE_JAVAW!" -Dfile.encoding=UTF-8 -cp build br.edu.unb.mazerunner.app.JanelaPrincipal
exit /b 0
