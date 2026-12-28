//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//private static final Logger logger = LogManager.getLogger(Recipe.class);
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

@Root(name = "recipe")
public class Recipe implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "sessionId")
    @CsvBindByName(column = "session_id")
    private long sessionId;

    @ElementMap(entry = "inputEntry", key = "resource", value = "quantity", attribute = true, required = false)
    @CsvCustomBindByName(column = "input", converter = ResourceIntMapConverter.class)
    private Map<ResourceType, Integer> input = new HashMap<>();

    @ElementMap(entry = "outputEntry", key = "resource", value = "quantity", attribute = true, required = false)
    @CsvCustomBindByName(column = "output", converter = ResourceIntMapConverter.class)
    private Map<ResourceType, Integer> output = new HashMap<>();

    public Recipe() {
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

    public Map<ResourceType, Integer> getInput() {
        return input;
    }

    public void setInput(Map<ResourceType, Integer> input) {
        this.input = input != null ? input : new HashMap<>();
    }

    public Map<ResourceType, Integer> getOutput() {
        return output;
    }

    public void setOutput(Map<ResourceType, Integer> output) {
        this.output = output != null ? output : new HashMap<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Recipe)) return false;
        Recipe recipe = (Recipe) o;
        return id == recipe.id
                && sessionId == recipe.sessionId
                && Objects.equals(input, recipe.input)
                && Objects.equals(output, recipe.output);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sessionId, input, output);
    }

    @Override
    public String toString() {
        return "Recipe{id=" + id + ", sessionId=" + sessionId + ", input=" + input + ", output=" + output + "}";
    }
}
