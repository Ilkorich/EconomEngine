package ru.sfedu.engine.history;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import ru.sfedu.engine.Constants;

/**
 * Сущность для хранения истории изменений объектов предметной области в MongoDB.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistoryContent {

    private String id;
    private String className;
    private Date createdDate;
    private String actor;
    private String methodName;
    private Map<String, Object> object;
    private HistoryStatus status;

    public HistoryContent() {
        this.id = UUID.randomUUID().toString();
        this.createdDate = new Date();
        this.actor = Constants.ACTOR_SYSTEM;
    }

    public HistoryContent(String className, String methodName, Map<String, Object> object, HistoryStatus status) {
        this();
        this.className = className;
        this.methodName = methodName;
        this.object = object;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public Map<String, Object> getObject() {
        return object;
    }

    public void setObject(Map<String, Object> object) {
        this.object = object;
    }

    public HistoryStatus getStatus() {
        return status;
    }

    public void setStatus(HistoryStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HistoryContent)) return false;
        HistoryContent that = (HistoryContent) o;
        return Objects.equals(id, that.id)
                && Objects.equals(className, that.className)
                && Objects.equals(actor, that.actor)
                && Objects.equals(methodName, that.methodName)
                && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, className, actor, methodName, status);
    }

    @Override
    public String toString() {
        return "HistoryContent{id='" + id + "', className='" + className
                + "', methodName='" + methodName + "', status=" + status + "}";
    }
}
