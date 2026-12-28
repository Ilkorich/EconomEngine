package ru.sfedu.engine.history;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.MapType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Утилита сериализации и десериализации объектов в JSON и Map через Jackson.
 */
public class JsonUtil {

    private static final Logger log = LogManager.getLogger(JsonUtil.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * Преобразует Java-объект в JSON-строку.
     *
     * @param obj исходный объект
     * @return Optional с JSON-строкой или пустой Optional при ошибке / null
     */
    public static Optional<String> objectToJson(Object obj) {
        if (obj == null) {
            log.warn("JsonUtil[0]: Cannot convert null object to JSON");
            return Optional.empty();
        }
        try {
            String json = MAPPER.writeValueAsString(obj);
            log.debug("JsonUtil[1]: Object {} converted to JSON successfully", obj.getClass().getSimpleName());
            return Optional.of(json);
        } catch (Exception e) {
            log.error("JsonUtil[2]: Error converting object to JSON: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Преобразует JSON-строку в объект указанного класса.
     *
     * @param json строка JSON
     * @param clazz целевой класс
     * @param <T> тип результата
     * @return Optional с десериализованным объектом или пустой Optional при ошибке
     */
    public static <T> Optional<T> jsonToObject(String json, Class<T> clazz) {
        if (json == null || json.isBlank() || clazz == null) {
            log.warn("JsonUtil[3]: Invalid input for jsonToObject");
            return Optional.empty();
        }
        try {
            T obj = MAPPER.readValue(json, clazz);
            log.debug("JsonUtil[4]: JSON converted to {} successfully", clazz.getSimpleName());
            return Optional.of(obj);
        } catch (Exception e) {
            log.error("JsonUtil[5]: Error converting JSON to {}: {}", clazz.getSimpleName(), e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Преобразует Java-объект в Map для сохранения в HistoryContent.
     *
     * @param obj исходный объект
     * @return Map с полями объекта
     * @throws IllegalArgumentException если объект равен null или не может быть преобразован
     */
    public static Map<String, Object> objectToMap(Object obj) {
        if (obj == null) {
            log.error("JsonUtil[6]: Cannot convert null object to Map");
            throw new IllegalArgumentException("Object cannot be null");
        }
        try {
            MapType mapType = MAPPER.getTypeFactory()
                    .constructMapType(LinkedHashMap.class, String.class, Object.class);
            Map<String, Object> map = MAPPER.convertValue(obj, mapType);
            log.debug("JsonUtil[7]: Object {} converted to Map", obj.getClass().getSimpleName());
            return map;
        } catch (Exception e) {
            log.error("JsonUtil[8]: Error converting object to Map: {}", e.getMessage());
            throw new IllegalArgumentException("Cannot convert object to Map", e);
        }
    }

    /**
     * Преобразует список Java-объектов в список Map-представлений (обратный метод к jsonArrayToObjectList).
     *
     * @param objects исходный список объектов
     * @param <T> тип элементов списка
     * @return список Map-представлений
     * @throws IllegalArgumentException если список равен null или не может быть преобразован
     */
    public static <T> List< Map<String, Object> > objectListToJsonArray(List<T> objects) {
        if (objects == null) {
            log.error("JsonUtil[9]: Cannot convert null list to JSON array");
            throw new IllegalArgumentException("Input list cannot be null");
        }
        try {
            MapType mapType = MAPPER.getTypeFactory()
                    .constructMapType(LinkedHashMap.class, String.class, Object.class);
            CollectionType listType = MAPPER.getTypeFactory()
                    .constructCollectionType(ArrayList.class, mapType);
            List< Map<String, Object> > result = MAPPER.convertValue(objects, listType);
            log.debug("JsonUtil[10]: List converted to JSON array, size={}", result.size());
            return result;
        } catch (Exception e) {
            log.error("JsonUtil[11]: Error converting list to JSON array: {}", e.getMessage());
            throw new IllegalArgumentException("Cannot convert list to JSON array", e);
        }
    }

    /**
     * Преобразует список Map в типизированный список объектов.
     *
     * @param map список Map-представлений объектов
     * @param tClass целевой класс элементов
     * @param <T> тип элементов списка
     * @return список объектов типа T
     * @throws ClassCastException если преобразование невозможно
     */
    public static <T> List<T> jsonArrayToObjectList(List< Map<String, Object> > map, Class<T> tClass) {
        if (map == null || tClass == null) {
            log.error("JsonUtil[12]: Null argument passed to jsonArrayToObjectList");
            throw new ClassCastException("Input list or target class is null");
        }
        try {
            CollectionType listType = MAPPER.getTypeFactory()
                    .constructCollectionType(ArrayList.class, tClass);
            List<T> objects = MAPPER.convertValue(map, listType);
            log.debug("JsonUtil[13]: JSON List converted to List<{}>, size={}", tClass.getSimpleName(), objects.size());
            return objects;
        } catch (Exception ex) {
            log.error("JsonUtil[14]: {}", ex.getMessage());
            throw new ClassCastException(ex.getMessage());
        }
    }
}