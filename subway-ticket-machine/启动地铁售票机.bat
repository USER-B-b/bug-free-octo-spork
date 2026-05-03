@echo off
cd /d %~dp0
if not exist target\subway-ticket-machine-1.0-SNAPSHOT.jar (
    echo 正在构建项目...
    call mvn package
)
java -jar target\subway-ticket-machine-1.0-SNAPSHOT.jar
