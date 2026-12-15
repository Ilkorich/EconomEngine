
package ru.sfedu.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.List;
import java.util.Map;

public class JsonUtil {
    private static final Logger log = LogManager.getLogger(JsonUtil.class);

    // Объект в JSON
    public static String objectToJson(Object obj) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(obj);
            log.debug("JsonUtil[1]: Object converted to JSON successfully");
            return json;
        } catch (Exception e) {
            log.error("JsonUtil[2]: Error converting object to JSON: {}", e.getMessage());
            return null;
        }
    }

    // JSON в List<T>
    public static <T> List<T> jsonArrayToObjectList(List<Map<String, Object>> map, Class<T> tClass) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            var listType = mapper.getTypeFactory().constructCollectionType(List.class, tClass);
            List<T> objects = mapper.convertValue(map, listType);
            log.debug("JsonUtil[3]: JSON List converted to List<{}>", tClass.getSimpleName());
            return objects;
        } catch (Exception ex) {
            log.error("JsonUtil[4]: {}", ex.getMessage());
            throw new ClassCastException(ex.getMessage());
        }
    }
}