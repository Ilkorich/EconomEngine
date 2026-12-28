package ru.sfedu.engine.api.jdbc;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.exception.DataProviderException;
import ru.sfedu.engine.util.PathUtil;

/**
 * Менеджер JDBC-подключений с переключением платформы СУБД (PostgreSQL / MySQL) через конфигурацию.
 */
public class JdbcConnectionManager {

    private static final Logger log = LogManager.getLogger(JdbcConnectionManager.class);

    private final String platform;
    private final String url;
    private final String user;
    private final String password;

    public JdbcConnectionManager() {
        this(PathUtil.resolvePath(Constants.JDBC_PLATFORM, Constants.DEFAULT_JDBC_PLATFORM));
    }

    public JdbcConnectionManager(String platform) {
        if (platform == null || platform.isBlank()) {
            throw new DataProviderException("Database platform must not be null or blank");
        }
        this.platform = platform.trim().toLowerCase();
        this.user = PathUtil.resolvePath(Constants.JDBC_USER, Constants.DEFAULT_JDBC_USER);
        this.password = PathUtil.resolvePath(Constants.JDBC_PASSWORD, Constants.DEFAULT_JDBC_PASSWORD);

        switch (this.platform) {
            case Constants.PLATFORM_POSTGRESQL:
                this.url = PathUtil.resolvePath(Constants.JDBC_POSTGRES_URL, Constants.DEFAULT_JDBC_POSTGRES_URL);
                break;
            case Constants.PLATFORM_MYSQL:
                this.url = PathUtil.resolvePath(Constants.JDBC_MYSQL_URL, Constants.DEFAULT_JDBC_MYSQL_URL);
                break;
            default:
                log.error("JdbcConnectionManager[ERROR]: Unsupported DB platform: {}", platform);
                throw new DataProviderException("Unsupported DB platform: " + platform);
        }

        log.debug("JdbcConnectionManager[0]: Configured platform={}, url={}", this.platform, this.url);
    }

    public String getPlatform() {
        return platform;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Выполняет DDL-скрипт schema.sql для создания всех таблиц в выбранной СУБД.
     */
    public void initSchema() {
        log.debug("initSchema[JDBC][1]: platform={}, url={}", platform, url);
        try (InputStream is = PathUtil.openResourceOrFile(Constants.DEFAULT_JDBC_SCHEMA);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
             Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            String sqlContent = reader.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));

            Arrays.stream(sqlContent.split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(sql -> {
                        try {
                            stmt.execute(sql);
                        } catch (SQLException ex) {
                            throw new DataProviderException("SQL error executing DDL: " + ex.getMessage(), ex);
                        }
                    });

            log.info("initSchema[JDBC][2]: Schema initialized on {}", platform);
        } catch (DataProviderException ex) {
            log.error("initSchema[JDBC][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("initSchema[JDBC][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("JDBC schema init error on " + platform, ex);
        }
    }
}
