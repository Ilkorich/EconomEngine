
package clases;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameSession {
    private static final Logger logger = LogManager.getLogger(GameSession.class);
    private long id;
    private boolean isActive;
    private List<Player> players; 
    private Market market;
    private ResourcePool resourcePool;
    private List<Recipe> recipes;

    public GameSession() {}

    public long getId() {return id;}
    public void setId(long id) {this.id = id;}

    public boolean isActive() {return isActive;}
    public void setActive(boolean active) {isActive = active;}

    public List<Player> getPlayers() {return players;}
    public void setPlayers(List<Player> players) {this.players = players;}

    public Market getMarket() {return market;}
    public void setMarket(Market market) {this.market = market;}

    public ResourcePool getResourcePool() {return resourcePool;}
    public void setResourcePool(ResourcePool resourcePool) {this.resourcePool = resourcePool;}

    public List<Recipe> getRecipes() {return recipes;}
    public void setRecipes(List<Recipe> recipes) {this.recipes = recipes;}
}
