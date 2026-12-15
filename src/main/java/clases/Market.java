package clases;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Market {
    private static final Logger logger = LogManager.getLogger(Market.class);
    private Map<ResourceType, Double> prices;
    public Market() {}
    
    public Map<ResourceType, Double> getPrices() {return prices;}
    public void setPrices(Map<ResourceType, Double> prices) {this.prices = prices;}
}
