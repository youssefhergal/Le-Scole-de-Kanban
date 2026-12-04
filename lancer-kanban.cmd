@echo off
rem Lance l application Kanban par double-clic (voir LANCER.md).
rem Ouvre Windows Terminal s il est installe (couleurs et cadres corrects), sinon PowerShell.
rem Les options sont transmises au script : lancer-kanban.cmd -NouvelleBase

cd /d "%~dp0"

where wt >nul 2>nul
if %errorlevel%==0 (
    start "" wt --title Kanban -d "%~dp0." powershell -NoExit -ExecutionPolicy Bypass -File "%~dp0lancer-kanban.ps1" %*
    exit /b
)

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0lancer-kanban.ps1" %*
pause
