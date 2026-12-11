@echo off
setlocal
set "NODE=%~dp0..\node-v26.13.1-win-x64\node.exe"
if exist "%~dp0..\node-v26.13.1-win-x64\node.cmd" set "NODE=%~dp0..\node-v26.13.1-win-x64\node.cmd"
"%NODE%" "%~dp0..\allure-3.33.0\node_modules\allure\cli.js" %*
