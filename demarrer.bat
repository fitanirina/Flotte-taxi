@echo off
set "ROOT=%~dp0"

echo ==================================================
echo    Flotte-taxi - demarrage en UN SEUL lancement
echo    API : http://localhost:8280
echo    UI  : http://localhost:4300
echo ==================================================
echo.

rem --- Java requis pour le backend ---
where java >nul 2>nul
if errorlevel 1 (
    echo [ERREUR] Java 17+ introuvable sur cette machine.
    echo          Installez-le UNE fois avec :
    echo              winget install Microsoft.OpenJDK.17
    echo          Redemarrez VS Code puis relancez demarrer.bat
    echo.
    pause
    exit /b 1
)

rem --- Dependances du frontend (une seule fois) ---
if not exist "%ROOT%frontend\node_modules" (
    echo Installation des dependances du frontend - npm install - 1 a 2 min...
    pushd "%ROOT%frontend"
    call npm install
    popd
)

rem --- Fenetre 1 : backend Spring Boot sur le port 8280 ---
start "Flotte-taxi - API 8280" /d "%ROOT%backend" cmd /k "mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev"

rem --- Fenetre 2 : frontend Angular sur le port 4300 ---
start "Flotte-taxi - UI 4300" /d "%ROOT%frontend" cmd /k "npm start"

rem --- Navigateur ---
echo Attente du demarrage... (1re execution : Maven -9 Mo - et compilation)
echo Attente que l'API reponde sur8280... (1re execution : Maven + compilation, jusqu'a 3 min)
set /a _tries=0
:waitapi
powershell -NoProfile -Command "try { Invoke-WebRequest 'http://localhost:8280/v3/api-docs' -UseBasicParsing -TimeoutSec 5 | Out-Null; exit 0 } catch { if ($_.Exception.Response) { exit 0 } else { exit1 } }" >nul 2>nul
if not errorlevel 1 goto apiready
set /a _tries+=1
if %_tries% geq 60 goto apitimeout
timeout /t 5 /nobreak >nul
goto waitapi
:apiready
echo API prete sur 8280 - ouverture du navigateur...
goto openbrowser
:apitimeout
echo [ATTENTION] L'API n'a pas repondu apres 5 min - lisez la fenetre "Flotte-taxi - API 8280".
:openbrowser
start "" http://localhost:4300

echo.
echo Termine : deux fenetres ouvertes - API (8280) et UI (4300).
echo Pour ARRETER le projet : fermez ces deux fenetres.
echo.
timeout /t 6 >nul
