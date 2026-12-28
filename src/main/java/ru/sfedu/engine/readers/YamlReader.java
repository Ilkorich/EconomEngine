package ru.sfedu.engine.readers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.util.PathUtil;

/**
 * Утилита чтения переменных окружения из файлов формата .yml / .yaml.
 */
public class YamlReader {

    private static final Logger log = LogManager.getLogger(YamlReader.class);
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());

    private static Optional<Object> resolveNode(String keyPath, String defaultPath) {
        if (keyPath == null || keyPath.isBlank()) {
            log.error("YamlReader[0]: KeyPath is null or blank");
            return Optional.empty();
        }
        String path = System.getProperty(Constants.CONFIG_PATH_YML, defaultPath);
        try (InputStream is = PathUtil.openResourceOrFile(path)) {
            Map<?, ?> root = YAML_MAPPER.readValue(is, Map.class);
            Object current = root;
            for (String segment : keyPath.split("\\.")) {
                if (current instanceof Map<?, ?> map) {
                    current = map.get(segment);
                } else {
                    return Optional.empty();
                }
            }
            log.debug("YamlReader[1]: Resolved keyPath={} from {}", keyPath, path);
            return Optional.ofNullable(current);
        } catch (Exception e) {
            log.error("YamlReader[2]: Error reading YAML keyPath={}: {}", keyPath, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Возвращает строковое значение по пути ключей (например, "db.url").
     *
     * @param keyPath путь к ключу через точку
     * @param defaultPath путь к файлу по умолчанию
     * @return строковое значение или пустая строка, если ключ не найден
     */
    public static String getProperty(String keyPath, String defaultPath) {
        try {
            return resolveNode(keyPath, defaultPath)
                    .map(Object::toString)
                    .orElse("");
        } catch (Exception e) {
            log.error("YamlReader[ERROR]: Error reading YAML property {}: {}", keyPath, e.getMessage());
            return "";
        }
    }

    /**
     * Возвращает список строк по указанному пути ключей.
     *
     * @param keyPath путь к ключу списка
     * @param defaultPath путь к файлу по умолчанию
     * @return список строк или пустой список, если ключ не найден
     */
    public static List<String> getList(String keyPath, String defaultPath) {
        try {
            Optional<Object> nodeOpt = resolveNode(keyPath, defaultPath);
            if (nodeOpt.isPresent() && nodeOpt.get() instanceof List<?> rawList) {
                List<String> result = rawList.stream()
                        .map(Object::toString)
                        .collect(Collectors.toList());
                log.info("YamlReader[3]: Loaded list keyPath={}, size={}", keyPath, result.size());
                return result;
            }
            log.warn("YamlReader[4]: List keyPath={} not found or not a list", keyPath);
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("YamlReader[ERROR]: Error parsing YAML list {}: {}", keyPath, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Возвращает словарь (целый ключ - строковое значение) по указанному пути ключей.
     *
     * @param keyPath путь к ключу словаря
     * @param defaultPath путь к файлу по умолчанию
     * @return словарь значений или пустой словарь при ошибке
     */
    public static Map<Integer, String> getMap(String keyPath, String defaultPath) {
        try {
            Optional<Object> nodeOpt = resolveNode(keyPath, defaultPath);
            if (nodeOpt.isEmpty() || !(nodeOpt.get() instanceof Map<?, ?> rawMap)) {
                log.warn("YamlReader[5]: Map keyPath={} not found or not a map", keyPath);
                return Collections.emptyMap();
            }
            Map<Integer, String> result = new LinkedHashMap<>();
            rawMap.forEach((k, v) -> result.put(Integer.parseInt(k.toString()), v.toString()));
            log.info("YamlReader[6]: Loaded map keyPath={}, size={}", keyPath, result.size());
            return result;
        } catch (Exception e) {
            log.error("YamlReader[7]: Error parsing YAML map keyPath={}: {}", keyPath, e.getMessage());
            return Collections.emptyMap();
        }
    }
}