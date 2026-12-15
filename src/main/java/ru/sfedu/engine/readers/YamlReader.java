
package ru.sfedu.engine.readers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.Constants;

import java.io.File;
import java.util.Map;

public class YamlReader {
    private static final Logger log = LogManager.getLogger(YamlReader.class);

    public static String getProperty(String keyPath, String defaultPath) {
        String path = System.getProperty(Constants.CONFIG_PATH_YML, defaultPath);
        try {
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            Map<String, Object> map = mapper.readValue(new File(path), Map.class);

            String[] keys = keyPath.split("\\.");
            Object current = map;
            for (String k : keys) {
                if (current instanceof Map) {
                    current = ((Map<?, ?>) current).get(k);
                } else {
                    return null;
                }
            }
            log.debug("YamlUtil[1]: Loaded config from {}", path);
            return current != null ? current.toString() : null;
        } catch (Exception e) {
            log.error("YamlUtil[2]: Error reading YAML: {}", e.getMessage());
            return null;
        }
    }
}
