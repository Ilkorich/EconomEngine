package ru.sfedu.engine.readers;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.util.PathUtil;

/**
 * Утилита чтения переменных окружения из файлов формата .properties.
 */
public class PropertiesReader {

    private static final Logger log = LogManager.getLogger(PropertiesReader.class);

    /**
     * Возвращает строковое значение параметра по ключу.
     *
     * @param key ключ параметра
     * @param defaultPath путь к файлу по умолчанию
     * @return значение параметра или пустая строка, если ключ не найден
     */
    public static String getProperty(String key, String defaultPath) {
        if (key == null || key.isBlank()) {
            log.error("PropertiesReader[0]: Key is null or blank");
            return "";
        }
        String path = System.getProperty(Constants.CONFIG_PATH_PROPERTIES, defaultPath);
        Properties props = new Properties();
        try (InputStream is = PathUtil.openResourceOrFile(path);
             InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            props.load(reader);
            String value = props.getProperty(key, "");
            log.debug("PropertiesReader[1]: Loaded key={} from {}", key, path);
            return value;
        } catch (Exception e) {
            log.error("PropertiesReader[2]: Error loading properties from {}: {}", path, e.getMessage());
            return "";
        }
    }

    /**
     * Возвращает список строк, разделённых запятой, по указанному ключу.
     *
     * @param key ключ параметра
     * @param defaultPath путь к файлу по умолчанию
     * @return список значений или пустой список при отсутствии ключа
     */
    public static List<String> getList(String key, String defaultPath) {
        try {
            String raw = getProperty(key, defaultPath);
            if (raw.isBlank()) {
                log.warn("PropertiesReader[3]: List key={} not found or empty", key);
                return Collections.emptyList();
            }
            List<String> result = Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            log.info("PropertiesReader[4]: Loaded list key={}, size={}", key, result.size());
            return result;
        } catch (Exception e) {
            log.error("PropertiesReader[ERROR]: Error parsing list key={}: {}", key, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Возвращает словарь (номер - значение) из строки формата "1:Январь,2:Февраль".
     *
     * @param key ключ параметра
     * @param defaultPath путь к файлу по умолчанию
     * @return словарь значений или пустой словарь при ошибке
     */
    public static Map<Integer, String> getMap(String key, String defaultPath) {
        try {
            String raw = getProperty(key, defaultPath);
            if (raw.isBlank()) {
                log.warn("PropertiesReader[5]: Map key={} not found or empty", key);
                return Collections.emptyMap();
            }
            Map<Integer, String> result = new LinkedHashMap<>();
            Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(entry -> {
                        String[] parts = entry.split(":", 2);
                        if (parts.length == 2) {
                            result.put(Integer.parseInt(parts[0].trim()), parts[1].trim());
                        }
                    });
            log.info("PropertiesReader[6]: Loaded map key={}, size={}", key, result.size());
            return result;
        } catch (Exception e) {
            log.error("PropertiesReader[7]: Error parsing map key={}: {}", key, e.getMessage());
            return Collections.emptyMap();
        }
    }
}