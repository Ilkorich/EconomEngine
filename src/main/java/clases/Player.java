package clases;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Player {
    private static final Logger logger = LogManager.getLogger(Player.class);
    private long id;
    private String name;
    private double money;
    private Inventory inventory;
    private List<Building> buildings;
    private List<Worker> workers;
    private Goal activeGoal;
    private List<TradeOffer> tradeOffers;
           
    public Player() {}

    public long getId() {return id;}
    public void setId(long id) {this.id = id;}

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    public double getMoney() {return money;}
    public void setMoney(double money) {this.money = money;}

    public Inventory getInventory() {return inventory;}
    public void setInventory(Inventory inventory) {this.inventory = inventory;}

    public List<Building> getBuildings() {return buildings;}
    public void setBuildings(List<Building> buildings) {this.buildings = buildings;}

    public List<Worker> getWorkers() {return workers;}
    public void setWorkers(List<Worker> workers) {this.workers = workers;}

    public Goal getActiveGoal() {return activeGoal;}
    public void setActiveGoal(Goal activeGoal) {this.activeGoal = activeGoal;}

    public List<TradeOffer> getTradeOffers() {return tradeOffers;}
    public void setTradeOffers(List<TradeOffer> tradeOffers) {this.tradeOffers = tradeOffers;}
}
