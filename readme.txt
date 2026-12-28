Проект: Economical_Engine («Экономический движок»)
==================================================

1. Требования к окружению
-------------------------
- JDK 23
- Apache Maven 3.x (или встроенный Maven в NetBeans 13)
- Docker Desktop (для MongoDB 7, PostgreSQL 16, MySQL 8.4)

2. Запуск баз данных в Docker
-----------------------------
Из корневой папки проекта выполнить:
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

5. Запуск в интерактивном режиме
--------------------------------------------------------------
    java -jar target/Economical_Engine-1.0-SNAPSHOT.jar

После появления приглашения "engine>" вводить команды без указания JAR:
    postgresql init-demo
    postgresql buy 1 1 TREE 10
    postgresql assets 1
    help
    exit
