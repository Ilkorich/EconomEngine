
package clases;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Worker {
    private static final Logger logger = LogManager.getLogger(Worker.class);
    private long id;
    private WorkerRole role;
    private int qualificationLevel;
    private double salary;
    private double productivity;
    private long idPlaceOfWork;
    private boolean isWork;

    public Worker() {}

    public long getId() {return id;}
    public void setId(long id) {this.id = id;}

    public WorkerRole getRole() {return role;}
    public void setRole(WorkerRole role) {this.role = role;}

    public int getQualificationLevel() {return qualificationLevel;}
    public void setQualificationLevel(int qualificationLevel) {this.qualificationLevel = qualificationLevel;}

    public double getSalary() {return salary;}
    public void setSalary(double salary) {this.salary = salary;}

    public double getProductivity() {return productivity;}
    public void setProductivity(double productivity) {this.productivity = productivity;}

    public long getIdPlaceOfWork() {return idPlaceOfWork;}
    public void setIdPlaceOfWork(long idPlaceOfWork) {this.idPlaceOfWork = idPlaceOfWork;}

    public boolean isWork() {return isWork;}
    public void setWork(boolean work) {isWork = work;}
}
