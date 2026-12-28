package ru.sfedu.engine.api.xml;

import java.util.ArrayList;
import java.util.List;
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

/**
 * Универсальная корневая XML-обёртка для списков любых сущностей предметной области.
 *
 * @param <T> тип сущности
 */
@Root(name = "records")
public class XmlListWrapper<T> {

    @ElementList(name = "items", entry = "item", required = false)
    private List<T> records = new ArrayList<>();

    public XmlListWrapper() {
    }

    public XmlListWrapper(List<T> records) {
        this.records = records != null ? new ArrayList<>(records) : new ArrayList<>();
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records != null ? records : new ArrayList<>();
    }
}
