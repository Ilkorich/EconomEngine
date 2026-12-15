
package clases;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TradeOffer {
    private static final Logger logger = LogManager.getLogger(TradeOffer.class);
    private long id;
    private Player sender;
    private Player receiver;
    private Map<ResourceType, Integer> offeredResources;
    private Map<ResourceType, Integer> requestedResources;
    private TradeStatus status;

    public TradeOffer() {}

    public long getId() {return id;}
    public void setId(long id) {this.id = id;}

    public Player getSender() {return sender;}
    public void setSender(Player sender) {this.sender = sender;}

    public Player getReceiver() {return receiver;}
    public void setReceiver(Player receiver) {this.receiver = receiver;}

    public Map<ResourceType, Integer> getOfferedResources() {return offeredResources;}
    public void setOfferedResources(Map<ResourceType, Integer> offeredResources) {this.offeredResources = offeredResources;}

    public Map<ResourceType, Integer> getRequestedResources() {return requestedResources;}
    public void setRequestedResources(Map<ResourceType, Integer> requestedResources) {this.requestedResources = requestedResources;}

    public TradeStatus getStatus() {return status;}
    public void setStatus(TradeStatus status) {this.status = status;}
}
