
package clases;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
public class Recipe {
    private static final Logger logger = LogManager.getLogger(Recipe.class);
    private long id;
    private Map<ResourceType, Integer> input;
    private Map<ResourceType, Integer> output;

    public Recipe() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public Map<ResourceType, Integer> getInput() {return input;}
    public void setInput(Map<ResourceType, Integer> input) {this.input = input;}

    public Map<ResourceType, Integer> getOutput() {return output;}
    public void setOutput(Map<ResourceType, Integer> output) {this.output = output;}
}
