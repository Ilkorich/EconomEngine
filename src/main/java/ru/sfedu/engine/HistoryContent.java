package ru.sfedu.engine;

import java.util.Date;
import java.util.UUID;
import ru.sfedu.engine.DB.HistoryStatus;
        
public class HistoryContent {
    private String id;
    private String className;
    private Date createdDate;
    private String actor;
    private String methodName;
    private String objectJson;
    private HistoryStatus status;

    public HistoryContent() {
        this.id = UUID.randomUUID().toString();
        this.createdDate = new Date();
        this.actor = "system";
    }
    
    public String getId() {return id;}
    public void setId(String id) {this.id = id;}
    public String getClassName() {return className;}
    public void setClassName(String className) {this.className = className;}
    public Date getCreatedDate() {return createdDate;}
    public void setCreatedDate(Date createdDate) {this.createdDate = createdDate;}
    public String getActor() {return actor;}
    public void setActor(String actor) {this.actor = actor;}
    public String getMethodName() {return methodName;}
    public void setMethodName(String methodName) {this.methodName = methodName;}
    public String getObjectJson() {return objectJson;}
    public void setObjectJson(String objectJson) {this.objectJson = objectJson;}
    public HistoryStatus getStatus() {return status;}
    public void setStatus(HistoryStatus status) {this.status = status;}
}