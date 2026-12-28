package ru.sfedu.engine.history;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.model.Player;
import static org.junit.Assert.*;

public class MongoRepositoryTest {

    private static final String TEST_COLLECTION = "history_test";
    private IMongoRepository repository;
    private final List<String> createdIds = new ArrayList<>();

    @Before
    public void setUp() {
        repository = new MongoRepository(
                Constants.DEFAULT_DB_URL,
                Constants.DEFAULT_DB_NAME,
                TEST_COLLECTION
        );
    }

    @After
    public void tearDown() {
        //createdIds.forEach(repository::deleteByHistoryId);
        createdIds.clear();
        repository.close();
    }

    private HistoryContent createSampleHistory(String className, String methodName) {
        Player player = new Player();
        player.setId(10L);
        player.setSessionId(1L);
        player.setName("Ivan");
        player.setMoney(100.0);

        HistoryContent history = new HistoryContent(
                className,
                methodName,
                JsonUtil.objectToMap(player),
                HistoryStatus.SUCCESS
        );
        createdIds.add(history.getId());
        return history;
    }

    @Test
    public void testSaveHistoryPositive() {
        HistoryContent history = createSampleHistory(Player.class.getSimpleName(), "saveRecord");
        repository.saveHistory(history);

        Optional<HistoryContent> found = repository.findByHistoryId(history.getId());
        assertTrue(found.isPresent());
        assertEquals(Constants.ACTOR_SYSTEM, found.get().getActor());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveHistoryNegative() {
        repository.saveHistory(null);
    }

    @Test
    public void testFindByHistoryIdPositive() {
        HistoryContent history = createSampleHistory(Player.class.getSimpleName(), "addMoney");
        repository.saveHistory(history);

        Optional<HistoryContent> found = repository.findByHistoryId(history.getId());
        assertTrue(found.isPresent());
        assertEquals("Player", found.get().getClassName());
        assertEquals("addMoney", found.get().getMethodName());
        assertEquals(HistoryStatus.SUCCESS, found.get().getStatus());
        assertNotNull(found.get().getObject());
        assertEquals("Ivan", found.get().getObject().get("name"));
        assertEquals(100.0, ((Number) found.get().getObject().get("money")).doubleValue(), 0.001);
    }

    @Test
    public void testFindByHistoryIdNegative() {
        Optional<HistoryContent> found = repository.findByHistoryId("non-existent-id-999");
        assertTrue(found.isEmpty());
    }

    @Test
    public void testFindByClassNamePositive() {
        HistoryContent history = createSampleHistory("Building", "buildStructure");
        repository.saveHistory(history);

        List<HistoryContent> list = repository.findByClassName("Building");
        assertFalse(list.isEmpty());
        assertTrue(list.stream().anyMatch(h -> h.getId().equals(history.getId())));
    }

    @Test
    public void testFindByClassNameNegative() {
        List<HistoryContent> list = repository.findByClassName("UnknownEntityClass");
        assertTrue(list.isEmpty());
    }

    @Test
    public void testFindByMethodNamePositive() {
        HistoryContent history = createSampleHistory("Worker", "hireWorkerUniqueTest");
        repository.saveHistory(history);

        List<HistoryContent> list = repository.findByMethodName("hireWorkerUniqueTest");
        assertFalse(list.isEmpty());
        assertTrue(list.stream().anyMatch(h -> h.getId().equals(history.getId())));
    }

    @Test
    public void testFindByMethodNameNegative() {
        List<HistoryContent> list = repository.findByMethodName("nonExistentMethodName");
        assertTrue(list.isEmpty());
    }

    @Test
    public void testGetAllHistoryPositive() {
        HistoryContent history = createSampleHistory("Player", "getAllCheck");
        repository.saveHistory(history);

        List<HistoryContent> all = repository.getAllHistory();
        assertFalse(all.isEmpty());
        assertTrue(all.stream().anyMatch(h -> h.getId().equals(history.getId())));
    }

    @Test
    public void testGetAllHistoryNegative() {
        try (IMongoRepository emptyRepo = new MongoRepository(
                Constants.DEFAULT_DB_URL,
                Constants.DEFAULT_DB_NAME,
                "empty_history_collection_test")) {
            List<HistoryContent> all = emptyRepo.getAllHistory();
            assertTrue(all.isEmpty());
        }
    }

    @Test
    public void testDeleteByHistoryIdPositive() {
        HistoryContent history = createSampleHistory("Player", "deleteCheck");
        repository.saveHistory(history);

        assertTrue(repository.deleteByHistoryId(history.getId()));
        assertTrue(repository.findByHistoryId(history.getId()).isEmpty());
    }

    @Test
    public void testDeleteByHistoryIdNegative() {
        assertFalse(repository.deleteByHistoryId("non-existent-id-delete"));
    }
}