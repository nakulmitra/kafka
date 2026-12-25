@echo off

echo Starting ZooKeeper...

start "ZooKeeper" cmd /k "\bin\windows\zookeeper-server-start.bat \config\zookeeper.properties"

timeout /t 10

echo Starting Kafka Broker...

start "Kafka Broker" cmd /k "\bin\windows\kafka-server-start.bat \config\server.properties"

echo Kafka infrastructure started.

pause