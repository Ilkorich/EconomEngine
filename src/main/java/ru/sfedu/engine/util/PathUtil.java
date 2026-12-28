package ru.sfedu.engine.util;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.readers.PropertiesReader;

/**
 * Утилита разрешения путей к файлам конфигурации и данных.
 */
public class PathUtil {

    private static final Logger log = LogManager.getLogger(PathUtil.class);

    /**
     * Определяет значение параметра по приоритету:
     * 1) JVM-свойство (-Dkey=...)
     * 2) значение из properties-конфига
     * 3) значение по умолчанию
     *
     * @param key ключ параметра
     * @param defaultValue значение по умолчанию
     * @return итоговое значение параметра (никогда не null)
     */
    public static String resolvePath(String key, String defaultValue) {
        String safeDefault = defaultValue != null ? defaultValue : "";
        try {
            if (key == null || key.isBlank()) {
                log.warn("PathUtil[0]: Empty key provided, returning default value");
                return safeDefault;
            }

            String sys = System.getProperty(key);
            if (sys != null && !sys.isBlank()) {
                log.debug("PathUtil[1]: Using system property {}={}", key, sys);
                return sys;
            }

            String fromProps = PropertiesReader.getProperty(key, Constants.DEFAULT_PROPERTIES_CONFIG);
            if (!fromProps.isBlank()) {
                log.debug("PathUtil[2]: Using properties value {}={}", key, fromProps);
                return fromProps;
            }

            log.debug("PathUtil[3]: Using default value {}={}", key, safeDefault);
            return safeDefault;
        } catch (Exception ex) {
            log.error("PathUtil[ERROR]: Error resolving path for key={}: {}", key, ex.getMessage(), ex);
            return safeDefault;
        }
    }

    /**
     * Открывает поток чтения файла сначала с диска, а если его нет — из ресурсов (classpath).
     *
     * @param path путь к файлу или имя ресурса
     * @return входной поток данных
     * @throws IOException если файл или ресурс не найден
     */
    public static InputStream openResourceOrFile(String path) throws IOException {
        try {
            if (path == null || path.isBlank()) {
                throw new FileNotFoundException("Empty configuration path");
            }

            Path filePath = Paths.get(path);
            if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                log.debug("PathUtil[4]: Opening file from filesystem: {}", filePath.toAbsolutePath());
                return Files.newInputStream(filePath);
            }

            InputStream resourceStream = PathUtil.class.getClassLoader().getResourceAsStream(path);
            if (resourceStream != null) {
                log.debug("PathUtil[5]: Opening resource from classpath: {}", path);
                return resourceStream;
            }

            log.error("PathUtil[6]: Resource or file not found: {}", path);
            throw new FileNotFoundException("Configuration resource not found: " + path);
        } catch (IOException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("PathUtil[7]: Unexpected error opening resource {}: {}", path, ex.getMessage(), ex);
            throw new IOException("Unexpected error opening resource: " + path, ex);
        }
    }
}