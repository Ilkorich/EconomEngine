//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//private static final Logger logger = LogManager.getLogger(TradeOffer.class);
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

@Root(name = "tradeOffer")
public class TradeOffer implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "senderPlayerId")
    @CsvBindByName(column = "sender_player_id")
    private long senderPlayerId;

    @Element(name = "receiverPlayerId")
    @CsvBindByName(column = "receiver_player_id")
    private long receiverPlayerId;

    @Element(name = "status", required = false)
    @CsvBindByName(column = "status")
    private TradeStatus status;

    @ElementMap(entry = "offeredEntry", key = "resource", value = "quantity", attribute = true, required = false)
    @CsvCustomBindByName(column = "offered_resources", converter = ResourceIntMapConverter.class)
    private Map<ResourceType, Integer> offeredResources = new HashMap<>();

    @ElementMap(entry = "requestedEntry", key = "resource", value = "quantity", attribute = true, required = false)
    @CsvCustomBindByName(column = "requested_resources", converter = ResourceIntMapConverter.class)
    private Map<ResourceType, Integer> requestedResources = new HashMap<>();

    public TradeOffer() {
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public long getSenderPlayerId() {
        return senderPlayerId;
    }

    public void setSenderPlayerId(long senderPlayerId) {
        this.senderPlayerId = senderPlayerId;
    }

    public long getReceiverPlayerId() {
        return receiverPlayerId;
    }

    public void setReceiverPlayerId(long receiverPlayerId) {
        this.receiverPlayerId = receiverPlayerId;
    }

    public TradeStatus getStatus() {
        return status;
    }

    public void setStatus(TradeStatus status) {
        this.status = status;
    }

    public Map<ResourceType, Integer> getOfferedResources() {
        return offeredResources;
    }

    public void setOfferedResources(Map<ResourceType, Integer> offeredResources) {
        this.offeredResources = offeredResources != null ? offeredResources : new HashMap<>();
    }

    public Map<ResourceType, Integer> getRequestedResources() {
        return requestedResources;
    }

    public void setRequestedResources(Map<ResourceType, Integer> requestedResources) {
        this.requestedResources = requestedResources != null ? requestedResources : new HashMap<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TradeOffer)) return false;
        TradeOffer that = (TradeOffer) o;
        return id == that.id
                && senderPlayerId == that.senderPlayerId
                && receiverPlayerId == that.receiverPlayerId
                && status == that.status
                && Objects.equals(offeredResources, that.offeredResources)
                && Objects.equals(requestedResources, that.requestedResources);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, senderPlayerId, receiverPlayerId, status, offeredResources, requestedResources);
    }

    @Override
    public String toString() {
        return "TradeOffer{id=" + id + ", senderPlayerId=" + senderPlayerId
                + ", receiverPlayerId=" + receiverPlayerId + ", status=" + status + "}";
    }
}
