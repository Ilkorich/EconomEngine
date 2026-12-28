package ru.sfedu.engine;

/**
 * Константы ключей конфигурации и значений по умолчанию.
 */
public final class Constants {

    private Constants() {
    }
    // Системные свойства для путей к файлам конфигурации (-D...)
    public static final String CONFIG_PATH_PROPERTIES = "config.path.properties";
    public static final String CONFIG_PATH_XML = "config.path.xml";
    public static final String CONFIG_PATH_YML = "config.path.yml";

    // Имена файлов конфигурации по умолчанию
    public static final String DEFAULT_PROPERTIES_CONFIG = "config.properties";
    public static final String DEFAULT_XML_CONFIG = "config.xml";
    public static final String DEFAULT_YML_CONFIG = "config.yml";

    // Общие настройки
    public static final String APP_NAME = "app.name";
    public static final String ACTOR_SYSTEM = "system";

    // MongoDB (история изменений, ЛР 4)
    public static final String DB_URL = "db.url";
    public static final String DB_NAME = "db.name";
    public static final String DB_COLLECTION = "db.collection";

    public static final String DEFAULT_DB_URL = "mongodb://localhost:27017";
    public static final String DEFAULT_DB_NAME = "economical_db";
    public static final String DEFAULT_DB_COLLECTION = "history";

    // JDBC (PostgreSQL / MySQL, ЛР 7)
    public static final String JDBC_PLATFORM = "jdbc.platform";
    public static final String JDBC_POSTGRES_URL = "jdbc.postgres.url";
    public static final String JDBC_MYSQL_URL = "jdbc.mysql.url";
    public static final String JDBC_USER = "jdbc.user";
    public static final String JDBC_PASSWORD = "jdbc.password";

    public static final String PLATFORM_POSTGRESQL = "postgresql";
    public static final String PLATFORM_MYSQL = "mysql";

    public static final String DEFAULT_JDBC_PLATFORM = PLATFORM_POSTGRESQL;
    public static final String DEFAULT_JDBC_POSTGRES_URL = "jdbc:postgresql://localhost:5432/economical_db";
    public static final String DEFAULT_JDBC_MYSQL_URL =
            "jdbc:mysql://localhost:3306/economical_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String DEFAULT_JDBC_SCHEMA = "schema.sql";
    public static final String DEFAULT_JDBC_USER = "engine_user";
    public static final String DEFAULT_JDBC_PASSWORD = "engine_pass";

    // Файловые провайдеры (CSV / XML, ЛР 5)
    public static final String CSV_DATA_DIR = "csv.data.dir";
    public static final String XML_DATA_DIR = "xml.data.dir";
    public static final String PLAYER_CSV_PATH = "player.csv.path";
    public static final String PLAYER_XML_PATH = "player.xml.path";

    public static final String DEFAULT_CSV_DATA_DIR = "data/csv";
    public static final String DEFAULT_XML_DATA_DIR = "data/xml";
    public static final String DEFAULT_PLAYER_CSV_PATH = "data/csv/players.csv";
    public static final String DEFAULT_PLAYER_XML_PATH = "data/xml/players.xml";

    // Ключи коллекций для ЛР 3
    public static final String PLANETS_LIST_KEY = "planets";
    public static final String MONTHS_MAP_KEY = "months";
}