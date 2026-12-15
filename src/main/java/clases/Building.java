
package clases;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Building {
    private static final Logger logger = LogManager.getLogger(Building.class);
    private long id;
    private BuildingType type;
    private int level;
    private int workerSlots;
    private List<Worker> nowWorker;
    private double careBuilding;
    private int storageCapacity;
    private List<Recipe> recipes;
           
     public Building() {}

    public long getId() {return id;}
    public void setId(long id) {this.id = id;}

    public BuildingType getType() {return type;}
    public void setType(BuildingType type) {this.type = type;}

    public int getLevel() {return level;}
    public void setLevel(int level) {this.level = level;}

    public int getWorkerSlots() {return workerSlots;}
    public void setWorkerSlots(int workerSlots) {this.workerSlots = workerSlots;}

    public List<Worker> getNowWorker() {return nowWorker;}
    public void setNowWorker(List<Worker> nowWorker) {this.nowWorker = nowWorker;}

    public double getCareBuilding() {return careBuilding;}
    public void setCareBuilding(double careBuilding) {this.careBuilding = careBuilding;}

    public int getStorageCapacity() {return storageCapacity;}
    public void setStorageCapacity(int storageCapacity) {this.storageCapacity = storageCapacity;}

    public List<Recipe> getRecipes() {return recipes;}
    public void setRecipes(List<Recipe> recipes) {this.recipes = recipes;}
}
