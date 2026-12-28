//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//private static final Logger logger = LogManager.getLogger(Market.class);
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
import ru.sfedu.engine.api.csv.ResourceDoubleMapConverter;

@Root(name = "market")
public class Market implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "sessionId")
    @CsvBindByName(column = "session_id")
    private long sessionId;

    @ElementMap(entry = "priceEntry", key = "resource", value = "price", attribute = true, required = false)
    @CsvCustomBindByName(column = "prices", converter = ResourceDoubleMapConverter.class)
    private Map<ResourceType, Double> prices = new HashMap<>();

    public Market() {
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

    public Map<ResourceType, Double> getPrices() {
        return prices;
    }

    public void setPrices(Map<ResourceType, Double> prices) {
        this.prices = prices != null ? prices : new HashMap<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Market)) return false;
        Market market = (Market) o;
        return id == market.id && sessionId == market.sessionId && Objects.equals(prices, market.prices);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sessionId, prices);
    }

    @Override
    public String toString() {
        return "Market{id=" + id + ", sessionId=" + sessionId + ", prices=" + prices + "}";
    }
}
