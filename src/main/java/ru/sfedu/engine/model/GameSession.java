//private static final Logger logger = LogManager.getLogger(GameSession.class);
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

@Root(name = "gameSession")
public class GameSession implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "isActive")
    @CsvBindByName(column = "is_active")
    private boolean isActive;

    @Transient
    @CsvIgnore
    private List<Player> players;

    @Transient
    @CsvIgnore
    private Market market;

    @Transient
    @CsvIgnore
    private ResourcePool resourcePool;

    @Transient
    @CsvIgnore
    private List<Recipe> recipes;

    public GameSession() {
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public Market getMarket() {
        return market;
    }

    public void setMarket(Market market) {
        this.market = market;
    }

    public ResourcePool getResourcePool() {
        return resourcePool;
    }

    public void setResourcePool(ResourcePool resourcePool) {
        this.resourcePool = resourcePool;
    }

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GameSession)) return false;
        GameSession that = (GameSession) o;
        return id == that.id && isActive == that.isActive;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, isActive);
    }

    @Override
    public String toString() {
        return "GameSession{id=" + id + ", isActive=" + isActive + "}";
    }
}