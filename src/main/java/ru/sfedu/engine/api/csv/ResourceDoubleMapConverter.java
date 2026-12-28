package ru.sfedu.engine.api.csv;

import com.opencsv.bean.AbstractBeanField;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import ru.sfedu.engine.model.ResourceType;

public class ResourceDoubleMapConverter extends AbstractBeanField<Object, String> {

    @Override
    protected Object convert(String value) throws CsvDataTypeMismatchException {
        Map<ResourceType, Double> map = new HashMap<>();
        if (value == null || value.isBlank()) {
            return map;
        }
        try {
            String[] pairs = value.split(";");
            for (String pair : pairs) {
                if (pair.isBlank()) continue;
                String[] kv = pair.split(":");
                if (kv.length != 2) {
                    throw new IllegalArgumentException("Invalid map entry: " + pair);
                }
                map.put(ResourceType.valueOf(kv[0].trim()), Double.parseDouble(kv[1].trim()));
            }
            return map;
        } catch (Exception e) {
            throw new CsvDataTypeMismatchException(value, Map.class, "Cannot parse Map<ResourceType, Double>: " + e.getMessage());
        }
    }

    @Override
    protected String convertToWrite(Object value) throws CsvDataTypeMismatchException {
        if (value == null) {
            return "";
        }
        if (!(value instanceof Map<?, ?> rawMap)) {
            throw new CsvDataTypeMismatchException(value, Map.class, "Expected Map");
        }
        return rawMap.entrySet().stream()
                .map(e -> e.getKey().toString() + ":" + e.getValue().toString())
                .collect(Collectors.joining(";"));
    }
}