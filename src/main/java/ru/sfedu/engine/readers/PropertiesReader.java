
package ru.sfedu.engine.readers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.Constants;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesReader {
    private static final Logger log = LogManager.getLogger(PropertiesReader.class);

    public static String getProperty(String key, String defaultPath) {
        String path = System.getProperty(Constants.CONFIG_PATH_PROPERTIES, defaultPath);
        Properties props = new Properties();
        try (InputStream is = new FileInputStream(path)) {
            props.load(is);
            log.debug("PropertiesUtil[1]: Loaded config from {}", path);
            return props.getProperty(key);
        } catch (Exception e) {
            log.error("PropertiesUtil[2]: Error loading properties: {}", e.getMessage());
            return null;
        }
    }
}
