//private static final Logger logger = LogManager.getLogger(Building.class);
package ru.sfedu.engine.model;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvIgnore;
import java.util.List;
import java.util.Objects;
import org.simpleframework.xml.Attribute;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;
import org.simpleframework.xml.Transient;
import ru.sfedu.engine.api.Identifiable;

@Root(name = "building")
public class Building implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "playerId")
    @CsvBindByName(column = "player_id")
    private long playerId;

    @Element(name = "type", required = false)
    @CsvBindByName(column = "building_type")
    private BuildingType type;

    @Element(name = "level")
    @CsvBindByName(column = "level")
    private int level;

    @Element(name = "workerSlots")
    @CsvBindByName(column = "worker_slots")
    private int workerSlots;

    @Element(name = "careBuilding")
    @CsvBindByName(column = "care_building")
    private double careBuilding;

    @Element(name = "storageCapacity")
    @CsvBindByName(column = "storage_capacity")
    private int storageCapacity;

    @Transient
    @CsvIgnore
    private List<Worker> nowWorker;

    public Building() {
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

    public BuildingType getType() {
        return type;
    }

    public void setType(BuildingType type) {
        this.type = type;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getWorkerSlots() {
        return workerSlots;
    }

    public void setWorkerSlots(int workerSlots) {
        this.workerSlots = workerSlots;
    }

    public double getCareBuilding() {
        return careBuilding;
    }

    public void setCareBuilding(double careBuilding) {
        this.careBuilding = careBuilding;
    }

    public int getStorageCapacity() {
        return storageCapacity;
    }

    public void setStorageCapacity(int storageCapacity) {
        this.storageCapacity = storageCapacity;
    }

    public List<Worker> getNowWorker() {
        return nowWorker;
    }

    public void setNowWorker(List<Worker> nowWorker) {
        this.nowWorker = nowWorker;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Building)) return false;
        Building building = (Building) o;
        return id == building.id
                && playerId == building.playerId
                && level == building.level
                && workerSlots == building.workerSlots
                && Double.compare(building.careBuilding, careBuilding) == 0
                && storageCapacity == building.storageCapacity
                && type == building.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, playerId, type, level, workerSlots, careBuilding, storageCapacity);
    }

    @Override
    public String toString() {
        return "Building{id=" + id + ", playerId=" + playerId + ", type=" + type
                + ", level=" + level + ", workerSlots=" + workerSlots + "}";
    }
}
