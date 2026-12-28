//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//private static final Logger logger = LogManager.getLogger(ResourcePool.class);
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

@Root(name = "resourcePool")
public class ResourcePool implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "sessionId")
    @CsvBindByName(column = "session_id")
    private long sessionId;

    @ElementMap(entry = "resourceEntry", key = "resource", value = "remaining", attribute = true, required = false)
    @CsvCustomBindByName(column = "remaining_resources", converter = ResourceIntMapConverter.class)
    private Map<ResourceType, Integer> remainingResources = new HashMap<>();

    public ResourcePool() {
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public long getSessionId() {
        return sessionId;
    }

    public void setSessionId(long sessionId) {
        this.sessionId = sessionId;
    }

    public Map<ResourceType, Integer> getRemainingResources() {
        return remainingResources;
    }

    public void setRemainingResources(Map<ResourceType, Integer> remainingResources) {
        this.remainingResources = remainingResources != null ? remainingResources : new HashMap<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResourcePool)) return false;
        ResourcePool that = (ResourcePool) o;
        return id == that.id
                && sessionId == that.sessionId
                && Objects.equals(remainingResources, that.remainingResources);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sessionId, remainingResources);
    }

    @Override
    public String toString() {
        return "ResourcePool{id=" + id + ", sessionId=" + sessionId + ", remainingResources=" + remainingResources + "}";
    }
}