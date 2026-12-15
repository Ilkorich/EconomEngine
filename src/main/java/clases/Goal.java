
package clases;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Goal {
    private static final Logger logger = LogManager.getLogger(Goal.class);
    private GoalType type;
    private double targetValue;
    private Object targetEntity;

    public Goal() {}

    public GoalType getType() {return type;}
    public void setType(GoalType type) {this.type = type;}

    public double getTargetValue() {return targetValue;}
    public void setTargetValue(double targetValue) {this.targetValue = targetValue;}
    
    public Object getTargetEntity() {return targetEntity;}
    public void setTargetEntity(Object targetEntity) {this.targetEntity = targetEntity;}
}
