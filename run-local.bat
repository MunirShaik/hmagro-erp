@echo off
setlocal
cd /d "%~dp0"
if "%DB_URL%"=="" set DB_URL=jdbc:postgresql://localhost:5432/hmagro_plough
if "%DB_USERNAME%"=="" set DB_USERNAME=postgres
if "%DB_PASSWORD%"=="" set DB_PASSWORD=postgres
call mvn spring-boot:run
endlocal
