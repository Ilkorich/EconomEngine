package ru.sfedu.engine.history;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.result.DeleteResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.util.PathUtil;

/**
 * Реализация репозитория истории изменений объектов на базе MongoDB.
 */
public class MongoRepository implements IMongoRepository {

    private static final Logger log = LogManager.getLogger(MongoRepository.class);

    private final MongoClient mongoClient;
    private final MongoCollection<Document> collection;
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public MongoRepository() {
        this(
                PathUtil.resolvePath(Constants.DB_URL, Constants.DEFAULT_DB_URL),
                PathUtil.resolvePath(Constants.DB_NAME, Constants.DEFAULT_DB_NAME),
                PathUtil.resolvePath(Constants.DB_COLLECTION, Constants.DEFAULT_DB_COLLECTION)
        );
    }

    public MongoRepository(String url, String dbName, String collectionName) {
        log.debug("MongoRepository[0]: Connecting to url={}, db={}, collection={}", url, dbName, collectionName);
        this.mongoClient = MongoClients.create(url);
        MongoDatabase database = this.mongoClient.getDatabase(dbName);
        this.collection = database.getCollection(collectionName);
        log.info("MongoRepository[1]: Connected to MongoDB ({}/{})", dbName, collectionName);
    }

    @Override
    public void saveHistory(HistoryContent history) {
        if (history == null || history.getClassName() == null || history.getClassName().isBlank()) {
            log.error("MongoRepository[2]: Invalid history object (null or empty className)");
            throw new IllegalArgumentException("HistoryContent and className must not be null or blank");
        }
        log.debug("MongoRepository[3]: Saving history for class={}, method={}",
                history.getClassName(), history.getMethodName());
        try {
            Map<String, Object> map = JsonUtil.objectToMap(history);
            Document doc = new Document(map);
            if (history.getCreatedDate() != null) {
                doc.put("createdDate", history.getCreatedDate());
            }
            collection.insertOne(doc);
            log.info("MongoRepository[4]: History record saved, id={}", history.getId());
        } catch (Exception e) {
            log.error("MongoRepository[5]: Error saving to MongoDB: {}", e.getMessage(), e);
            throw new RuntimeException("Error saving history to MongoDB", e);
        }
    }

    @Override
    public Optional<HistoryContent> findByHistoryId(String id) {
        if (id == null || id.isBlank()) {
            log.warn("MongoRepository[6]: Empty id passed to findByHistoryId");
            return Optional.empty();
        }
        log.debug("MongoRepository[7]: Finding history by id={}", id);
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            log.info("MongoRepository[8]: History record id={} found={}", id, doc != null);
            return doc != null
                    ? Optional.of(mapper.convertValue(doc, HistoryContent.class))
                    : Optional.empty();
        } catch (Exception e) {
            log.error("MongoRepository[9]: Error finding history by id={}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<HistoryContent> findByClassName(String className) {
        if (className == null || className.isBlank()) {
            log.warn("MongoRepository[10]: Empty className passed to findByClassName");
            return Collections.emptyList();
        }
        log.debug("MongoRepository[11]: Finding history by className={}", className);
        try {
            List<Document> docs = new ArrayList<>();
            collection.find(Filters.eq("className", className)).into(docs);
            List<HistoryContent> result = convertDocuments(docs);
            log.info("MongoRepository[12]: Found {} records for className={}", result.size(), className);
            return result;
        } catch (Exception e) {
            log.error("MongoRepository[13]: Error finding history by className={}: {}", className, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<HistoryContent> findByMethodName(String methodName) {
        if (methodName == null || methodName.isBlank()) {
            log.warn("MongoRepository[14]: Empty methodName passed to findByMethodName");
            return Collections.emptyList();
        }
        log.debug("MongoRepository[15]: Finding history by methodName={}", methodName);
        try {
            List<Document> docs = new ArrayList<>();
            collection.find(Filters.eq("methodName", methodName)).into(docs);
            List<HistoryContent> result = convertDocuments(docs);
            log.info("MongoRepository[16]: Found {} records for methodName={}", result.size(), methodName);
            return result;
        } catch (Exception e) {
            log.error("MongoRepository[17]: Error finding history by methodName={}: {}", methodName, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<HistoryContent> getAllHistory() {
        log.debug("MongoRepository[18]: Loading all history records");
        try {
            List<Document> docs = new ArrayList<>();
            collection.find().into(docs);
            List<HistoryContent> result = convertDocuments(docs);
            log.info("MongoRepository[19]: Loaded {} total history records", result.size());
            return result;
        } catch (Exception e) {
            log.error("MongoRepository[20]: Error loading all history: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public boolean deleteByHistoryId(String id) {
        if (id == null || id.isBlank()) {
            log.warn("MongoRepository[21]: Empty id passed to deleteByHistoryId");
            return false;
        }
        log.debug("MongoRepository[22]: Deleting history by id={}", id);
        try {
            DeleteResult res = collection.deleteOne(Filters.eq("id", id));
            boolean deleted = res.getDeletedCount() > 0;
            log.info("MongoRepository[23]: Deleted id={}, success={}", id, deleted);
            return deleted;
        } catch (Exception e) {
            log.error("MongoRepository[24]: Error deleting history id={}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    private List<HistoryContent> convertDocuments(List<Document> docs) {
        return docs.stream()
                .map(doc -> mapper.convertValue(doc, HistoryContent.class))
                .collect(Collectors.toList());
    }

    @Override
    public void close() {
        try {
            if (mongoClient != null) {
                mongoClient.close();
                log.debug("MongoRepository[25]: MongoClient closed");
            }
        } catch (Exception ex) {
            log.error("MongoRepository[26]: Error closing MongoClient: {}", ex.getMessage(), ex);
        }
    }
}