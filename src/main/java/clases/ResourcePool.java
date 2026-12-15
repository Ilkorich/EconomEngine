
package clases;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourcePool {
    private static final Logger logger = LogManager.getLogger(ResourcePool.class);
    private Map<ResourceType, Integer> remainingResources;

    public ResourcePool() {}

    public Map<ResourceType, Integer> getRemainingResources() {return remainingResources;}
    public void setRemainingResources(Map<ResourceType, Integer> remainingResources) {this.remainingResources = remainingResources;}
}