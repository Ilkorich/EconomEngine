Проект: Economical_Engine («Экономический движок»)
==================================================

1. Требования к окружению
-------------------------
- JDK 23
- Apache Maven 3.x (или встроенный Maven в NetBeans 13)
- Docker Desktop (для MongoDB 7, PostgreSQL 16, MySQL 8.4)

2. Запуск баз данных в Docker
-----------------------------
Из корневой папки проекта выполните:
    docker compose up -d
    docker ps

Запущенные сервисы:
- MongoDB:    localhost:27017 (db: economical_db, collection: history)
- PostgreSQL: localhost:5432  (db: economical_db, user: engine_user, pass: engine_pass)
- MySQL:      localhost:3306  (db: economical_db, user: engine_user, pass: engine_pass)

3. Сборка проекта и прогон всех модульных тестов
------------------------------------------------
В NetBeans: ПКМ по проекту -> Clean and Build (или Run Maven -> Goals: clean package).
Из терминала (если mvn добавлен в PATH):
    mvn clean package

После сборки исполняемый fat-JAR находится в:
    target/Economical_Engine-1.0-SNAPSHOT.jar

4. Конфигурация и переопределение параметров
--------------------------------------------
Файлы конфигурации по умолчанию расположены в src/main/resources/:
- config.properties
- config.xml
- config.yml
- log4j2.xml
- schema.sql

Любой путь или параметр можно переопределить через JVM-свойства (-D):
    -Dconfig.path.properties=/path/to/custom.properties
    -Djdbc.platform=mysql

5. Примеры запуска CLI
----------------------
Справка по командам:
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar --help

Инициализация демо-мира (в CSV / XML / PostgreSQL / MySQL):
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql init-demo

Добыча ресурсов:
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql mine 1 1 IRON 20

Покупка ресурсов на рынке (с пересчётом цены):
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql buy 1 1 TREE 10

Строительство здания и найм работника:
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql build 1 1 MINE 200
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql worker-hire 1 1 MINER 50 2.0

Просмотр активов игрока и статистики сессии:
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql assets 1
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql stats-dev 1
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar postgresql stats-res 1

5. Запуск в интерактивном режиме (один раз открыть приложение)
--------------------------------------------------------------
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar

После появления приглашения "engine>" вводите команды без указания JAR:
    postgresql init-demo
    postgresql buy 1 1 TREE 10
    postgresql assets 1
    help
    exit