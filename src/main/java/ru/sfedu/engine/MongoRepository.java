/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ru.sfedu.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;

public class MongoRepository {
    private static final Logger log = LogManager.getLogger(MongoRepository.class);
    private MongoCollection<Document> collection;

    public MongoRepository() {
        MongoClient mongoClient = MongoClients.create("mongodb+srv://korsuniluha_db_user:iy24oMDstk1LvTXW@economeenginetest.pytlvpv.mongodb.net/");
        MongoDatabase database = mongoClient.getDatabase("economical_db");
        this.collection = database.getCollection("history");
        log.info("MongoRepository[1]: Connected to MongoDB");
    }

    public void saveHistory(HistoryContent history) {
        log.debug("MongoRepository[2]: Saving history for class {}", history.getClassName());
        try {
            ObjectMapper mapper = new ObjectMapper();
            Document doc = Document.parse(mapper.writeValueAsString(history));
            collection.insertOne(doc);
            log.info("MongoRepository[3]: History record saved. ID: {}", history.getId());
        } catch (Exception e) {
            log.error("MongoRepository[4]: Error saving to MongoDB: {}", e.getMessage());
        }
    }
}