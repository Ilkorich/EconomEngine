//private static final Logger logger = LogManager.getLogger(Inventory.class);
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
package ru.sfedu.engine.model;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvCustomBindByName;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.simpleframework.xml.Attribute;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.ElementMap;
import org.simpleframework.xml.Root;
import ru.sfedu.engine.api.Identifiable;
import ru.sfedu.engine.api.csv.ResourceIntMapConverter;

@Root(name = "inventory")
public class Inventory implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "playerId")
    @CsvBindByName(column = "player_id")
    private long playerId;

    @ElementMap(entry = "item", key = "resource", value = "quantity", attribute = true, required = false)
    @CsvCustomBindByName(column = "items", converter = ResourceIntMapConverter.class)
    private Map<ResourceType, Integer> items = new HashMap<>();

    public Inventory() {
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(long playerId) {
        this.playerId = playerId;
    }

    public Map<ResourceType, Integer> getItems() {
        return items;
    }

    public void setItems(Map<ResourceType, Integer> items) {
        this.items = items != null ? items : new HashMap<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Inventory)) return false;
        Inventory that = (Inventory) o;
        return id == that.id && playerId == that.playerId && Objects.equals(items, that.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, playerId, items);
    }

    @Override
    public String toString() {
        return "Inventory{id=" + id + ", playerId=" + playerId + ", items=" + items + "}";
    }
}