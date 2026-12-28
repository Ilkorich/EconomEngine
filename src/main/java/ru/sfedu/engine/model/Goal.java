//private static final Logger logger = LogManager.getLogger(Goal.class);
package ru.sfedu.engine.model;

import com.opencsv.bean.CsvBindByName;
import java.util.Objects;
import org.simpleframework.xml.Attribute;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;
import ru.sfedu.engine.api.Identifiable;

@Root(name = "goal")
public class Goal implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "playerId")
    @CsvBindByName(column = "player_id")
    private long playerId;

    @Element(name = "type", required = false)
    @CsvBindByName(column = "goal_type")
    private GoalType type;

    @Element(name = "targetValue")
    @CsvBindByName(column = "target_value")
    private double targetValue;

    @Element(name = "targetEntity", required = false)
    @CsvBindByName(column = "target_entity")
    private String targetEntity;

    public Goal() {
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(long playerId) {
        this.playerId = playerId;
    }

    public GoalType getType() {
        return type;
    }

    public void setType(GoalType type) {
        this.type = type;
    }

    public double getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(double targetValue) {
        this.targetValue = targetValue;
    }

    public String getTargetEntity() {
        return targetEntity;
    }

    public void setTargetEntity(String targetEntity) {
        this.targetEntity = targetEntity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Goal)) return false;
        Goal goal = (Goal) o;
        return id == goal.id
                && playerId == goal.playerId
                && Double.compare(goal.targetValue, targetValue) == 0
                && type == goal.type
                && Objects.equals(targetEntity, goal.targetEntity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, playerId, type, targetValue, targetEntity);
    }

    @Override
    public String toString() {
        return "Goal{id=" + id + ", playerId=" + playerId + ", type=" + type
                + ", targetValue=" + targetValue + ", targetEntity='" + targetEntity + "'}";
    }
}
