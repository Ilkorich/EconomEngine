//private static final Logger logger = LogManager.getLogger(Player.class);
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

@Root(name = "player")
public class Player implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "sessionId")
    @CsvBindByName(column = "session_id")
    private long sessionId;

    @Element(name = "name", required = false)
    @CsvBindByName(column = "name")
    private String name;

    @Element(name = "money")
    @CsvBindByName(column = "money")
    private double money;

    @Transient
    @CsvIgnore
    private Inventory inventory;

    @Transient
    @CsvIgnore
    private List<Building> buildings;

    @Transient
    @CsvIgnore
    private List<Worker> workers;

    @Transient
    @CsvIgnore
    private Goal activeGoal;

    @Transient
    @CsvIgnore
    private List<TradeOffer> tradeOffers;

    public Player() {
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMoney() {
        return money;
    }

    public void setMoney(double money) {
        this.money = money;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public List<Building> getBuildings() {
        return buildings;
    }

    public void setBuildings(List<Building> buildings) {
        this.buildings = buildings;
    }

    public List<Worker> getWorkers() {
        return workers;
    }

    public void setWorkers(List<Worker> workers) {
        this.workers = workers;
    }

    public Goal getActiveGoal() {
        return activeGoal;
    }

    public void setActiveGoal(Goal activeGoal) {
        this.activeGoal = activeGoal;
    }

    public List<TradeOffer> getTradeOffers() {
        return tradeOffers;
    }

    public void setTradeOffers(List<TradeOffer> tradeOffers) {
        this.tradeOffers = tradeOffers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player)) return false;
        Player player = (Player) o;
        return id == player.id
                && sessionId == player.sessionId
                && Double.compare(player.money, money) == 0
                && Objects.equals(name, player.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sessionId, name, money);
    }

    @Override
    public String toString() {
        return "Player{id=" + id + ", sessionId=" + sessionId + ", name='" + name + "', money=" + money + "}";
    }
}
