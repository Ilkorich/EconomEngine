//private static final Logger logger = LogManager.getLogger(Worker.class);
package ru.sfedu.engine.model;

import com.opencsv.bean.CsvBindByName;
import java.util.Objects;
import org.simpleframework.xml.Attribute;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;
import ru.sfedu.engine.api.Identifiable;

@Root(name = "worker")
public class Worker implements Identifiable {

    @Attribute(name = "id")
    @CsvBindByName(column = "id")
    private long id;

    @Element(name = "playerId")
    @CsvBindByName(column = "player_id")
    private long playerId;

    @Element(name = "idPlaceOfWork", required = false)
    @CsvBindByName(column = "building_id")
    private Long idPlaceOfWork;

    @Element(name = "role", required = false)
    @CsvBindByName(column = "role")
    private WorkerRole role;

    @Element(name = "qualificationLevel")
    @CsvBindByName(column = "qualification_level")
    private int qualificationLevel;

    @Element(name = "salary")
    @CsvBindByName(column = "salary")
    private double salary;

    @Element(name = "productivity")
    @CsvBindByName(column = "productivity")
    private double productivity;

    @Element(name = "isWork")
    @CsvBindByName(column = "is_work")
    private boolean isWork;

    public Worker() {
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

    public Long getIdPlaceOfWork() {
        return idPlaceOfWork;
    }

    public void setIdPlaceOfWork(Long idPlaceOfWork) {
        this.idPlaceOfWork = idPlaceOfWork;
    }

    public WorkerRole getRole() {
        return role;
    }

    public void setRole(WorkerRole role) {
        this.role = role;
    }

    public int getQualificationLevel() {
        return qualificationLevel;
    }

    public void setQualificationLevel(int qualificationLevel) {
        this.qualificationLevel = qualificationLevel;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public double getProductivity() {
        return productivity;
    }

    public void setProductivity(double productivity) {
        this.productivity = productivity;
    }

    public boolean isWork() {
        return isWork;
    }

    public void setWork(boolean work) {
        this.isWork = work;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Worker)) return false;
        Worker worker = (Worker) o;
        return id == worker.id
                && playerId == worker.playerId
                && qualificationLevel == worker.qualificationLevel
                && Double.compare(worker.salary, salary) == 0
                && Double.compare(worker.productivity, productivity) == 0
                && isWork == worker.isWork
                && Objects.equals(idPlaceOfWork, worker.idPlaceOfWork)
                && role == worker.role;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, playerId, idPlaceOfWork, role, qualificationLevel, salary, productivity, isWork);
    }

    @Override
    public String toString() {
        return "Worker{id=" + id + ", playerId=" + playerId + ", role=" + role
                + ", qualificationLevel=" + qualificationLevel + ", isWork=" + isWork + "}";
    }
}
