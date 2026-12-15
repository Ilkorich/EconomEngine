
package clases;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
public class Inventory {
    private static final Logger logger = LogManager.getLogger(Inventory.class);
    private Map<ResourceType, Integer> items;

    public Inventory() {}

    public Map<ResourceType, Integer> getItems() {return items;}
    public void setItems(Map<ResourceType, Integer> items) {this.items = items;}
}
