package ru.sfedu.engine.api.jdbc;

import java.util.List;
import java.util.Optional;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.TestBase;
import ru.sfedu.engine.exception.DataProviderException;
import ru.sfedu.engine.history.IMongoRepository;
import ru.sfedu.engine.history.MongoRepository;
import ru.sfedu.engine.model.Inventory;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.Recipe;
import ru.sfedu.engine.model.ResourceType;
import static org.junit.Assert.*;

public class DataProviderJdbcTest extends TestBase {

    private static IMongoRepository historyRepo;

    @BeforeClass
    public static void setUpClass() {
        historyRepo = new MongoRepository(
                Constants.DEFAULT_DB_URL,
                Constants.DEFAULT_DB_NAME,
                "history_test"
        );
    }

    @AfterClass
    public static void tearDownClass() {
        if (historyRepo != null) {
            historyRepo.close();
        }
    }

    // 1. Переключение платформы через конфиг / -D

    @Test
    public void testSwitchPlatformPositive() {
        String prev = System.getProperty(Constants.JDBC_PLATFORM);
        try {
            System.setProperty(Constants.JDBC_PLATFORM, Constants.PLATFORM_POSTGRESQL);
            DataProviderJdbc<Player> pgProvider = new DataProviderJdbc<>(Player.class, historyRepo);
            assertEquals(Constants.PLATFORM_POSTGRESQL, pgProvider.getPlatform());

            System.setProperty(Constants.JDBC_PLATFORM, Constants.PLATFORM_MYSQL);
            DataProviderJdbc<Player> mysqlProvider = new DataProviderJdbc<>(Player.class, historyRepo);
            assertEquals(Constants.PLATFORM_MYSQL, mysqlProvider.getPlatform());
        } finally {
            restoreProperty(Constants.JDBC_PLATFORM, prev);
        }
    }

    @Test(expected = DataProviderException.class)
    public void testSwitchPlatformNegative() {
        new DataProviderJdbc<>(Player.class, "oracle", historyRepo);
    }

    // 2. initDataSource()

    @Test
    public void testInitDataSourcePositive() {
        DataProviderJdbc<Player> pg = new DataProviderJdbc<>(Player.class, Constants.PLATFORM_POSTGRESQL, historyRepo);
        DataProviderJdbc<Player> mysql = new DataProviderJdbc<>(Player.class, Constants.PLATFORM_MYSQL, historyRepo);
        pg.initDataSource();
        mysql.initDataSource();
        assertNotNull(pg.getAll());
        assertNotNull(mysql.getAll());
    }

    @Test(expected = DataProviderException.class)
    public void testInitDataSourceNegative() {
        String prev = System.getProperty(Constants.JDBC_POSTGRES_URL);
        try {
            System.setProperty(Constants.JDBC_POSTGRES_URL, "jdbc:invalid://bad");
            DataProviderJdbc<Player> provider =
                    new DataProviderJdbc<>(Player.class, Constants.PLATFORM_POSTGRESQL, historyRepo);
            provider.initDataSource();
        } finally {
            restoreProperty(Constants.JDBC_POSTGRES_URL, prev);
        }
    }

    // 3. saveRecord()

    @Test
    public void testSaveRecordPositive() {
        checkSaveOnPlatform(Constants.PLATFORM_POSTGRESQL, 101L);
        checkSaveOnPlatform(Constants.PLATFORM_MYSQL, 201L);
    }

    @Test(expected = DataProviderException.class)
    public void testSaveRecordNegative() {
        DataProviderJdbc<Player> provider =
                new DataProviderJdbc<>(Player.class, Constants.PLATFORM_POSTGRESQL, historyRepo);
        provider.saveRecord(null);
    }

    // 4. getRecordById()

    @Test
    public void testGetRecordByIdPositive() {
        checkGetByIdOnPlatform(Constants.PLATFORM_POSTGRESQL, 102L);
        checkGetByIdOnPlatform(Constants.PLATFORM_MYSQL, 202L);
    }

    @Test
    public void testGetRecordByIdNotFound() {
        DataProviderJdbc<Player> pg = new DataProviderJdbc<>(Player.class, Constants.PLATFORM_POSTGRESQL, historyRepo);
        pg.initDataSource();
        assertTrue(pg.getRecordById(999999L).isEmpty());

        DataProviderJdbc<Player> mysql = new DataProviderJdbc<>(Player.class, Constants.PLATFORM_MYSQL, historyRepo);
        mysql.initDataSource();
        assertTrue(mysql.getRecordById(999999L).isEmpty());
    }

    @Test(expected = DataProviderException.class)
    public void testGetRecordByIdNegative() {
        DataProviderJdbc<Player> pg = new DataProviderJdbc<>(Player.class, Constants.PLATFORM_POSTGRESQL, historyRepo);
        pg.getRecordById(-10L);
    }

    // 5. getAll()

    @Test
    public void testGetAllPositive() {
        checkGetAllOnPlatform(Constants.PLATFORM_POSTGRESQL, 103L);
        checkGetAllOnPlatform(Constants.PLATFORM_MYSQL, 203L);
    }

    @Test(expected = DataProviderException.class)
    public void testGetAllNegative() {
        String prev = System.getProperty(Constants.JDBC_POSTGRES_URL);
        try {
            System.setProperty(Constants.JDBC_POSTGRES_URL, "jdbc:invalid://bad");
            DataProviderJdbc<Player> provider =
                    new DataProviderJdbc<>(Player.class, Constants.PLATFORM_POSTGRESQL, historyRepo);
            provider.getAll();
        } finally {
            restoreProperty(Constants.JDBC_POSTGRES_URL, prev);
        }
    }

    // 6. deleteRecord()

    @Test
    public void testDeleteRecordPositive() {
        checkDeleteOnPlatform(Constants.PLATFORM_POSTGRESQL, 104L);
        checkDeleteOnPlatform(Constants.PLATFORM_MYSQL, 204L);
    }

    @Test(expected = DataProviderException.class)
    public void testDeleteRecordNegative() {
        DataProviderJdbc<Player> provider =
                new DataProviderJdbc<>(Player.class, Constants.PLATFORM_POSTGRESQL, historyRepo);
        provider.initDataSource();
        provider.deleteRecord(createTestPlayer(888888L, 1L, "Ghost", 0.0));
    }

    // 7. Сложные сущности с дочерними таблицами (Map) на обеих СУБД

    @Test
    public void testComplexEntitiesOnBothPlatforms() {
        checkComplexEntitiesOnPlatform(Constants.PLATFORM_POSTGRESQL, 301L);
        checkComplexEntitiesOnPlatform(Constants.PLATFORM_MYSQL, 401L);
    }

    // --- Вспомогательные методы ---

    private void checkSaveOnPlatform(String platform, long id) {
        DataProviderJdbc<Player> provider = new DataProviderJdbc<>(Player.class, platform, historyRepo);
        provider.initDataSource();
        Player p = createTestPlayer(id, 1L, "Ivan", 100.0);
        try {
            provider.saveRecord(p);
            Optional<Player> saved = provider.getRecordById(id);
            assertTrue(saved.isPresent());
            assertEquals("Ivan", saved.get().getName());
            assertEquals(100.0, saved.get().getMoney(), 0.0001);

            p.setName("Petr");
            p.setMoney(250.0);
            provider.saveRecord(p);
            Optional<Player> updated = provider.getRecordById(id);
            assertTrue(updated.isPresent());
            assertEquals("Petr", updated.get().getName());
            assertEquals(250.0, updated.get().getMoney(), 0.0001);
        } finally {
            if (provider.getRecordById(id).isPresent()) {
                provider.deleteRecord(p);
            }
        }
    }

    private void checkGetByIdOnPlatform(String platform, long id) {
        DataProviderJdbc<Player> provider = new DataProviderJdbc<>(Player.class, platform, historyRepo);
        provider.initDataSource();
        Player p = createTestPlayer(id, 1L, "Anna", 500.0);
        try {
            provider.saveRecord(p);
            Optional<Player> found = provider.getRecordById(id);
            assertTrue(found.isPresent());
            assertEquals(id, found.get().getId());
            assertEquals("Anna", found.get().getName());
        } finally {
            if (provider.getRecordById(id).isPresent()) {
                provider.deleteRecord(p);
            }
        }
    }

    private void checkGetAllOnPlatform(String platform, long id) {
        DataProviderJdbc<Player> provider = new DataProviderJdbc<>(Player.class, platform, historyRepo);
        provider.initDataSource();
        Player p = createTestPlayer(id, 1L, "Elena", 300.0);
        try {
            provider.saveRecord(p);
            List<Player> all = provider.getAll();
            assertFalse(all.isEmpty());
            assertTrue(all.stream().anyMatch(item -> item.getId() == id));
        } finally {
            if (provider.getRecordById(id).isPresent()) {
                provider.deleteRecord(p);
            }
        }
    }

    private void checkDeleteOnPlatform(String platform, long id) {
        DataProviderJdbc<Player> provider = new DataProviderJdbc<>(Player.class, platform, historyRepo);
        provider.initDataSource();
        Player p = createTestPlayer(id, 1L, "Sergey", 150.0);
        provider.saveRecord(p);
        assertTrue(provider.getRecordById(id).isPresent());

        provider.deleteRecord(p);
        assertTrue(provider.getRecordById(id).isEmpty());
    }

    private void checkComplexEntitiesOnPlatform(String platform, long id) {
        DataProviderJdbc<Inventory> invProvider = new DataProviderJdbc<>(Inventory.class, platform, historyRepo);
        DataProviderJdbc<Recipe> recProvider = new DataProviderJdbc<>(Recipe.class, platform, historyRepo);
        invProvider.initDataSource();

        Inventory inv = createTestInventory(id, 10L);
        Recipe rec = createTestRecipe(id, 1L);
        try {
            invProvider.saveRecord(inv);
            Optional<Inventory> foundInv = invProvider.getRecordById(id);
            assertTrue(foundInv.isPresent());
            assertEquals(Integer.valueOf(15), foundInv.get().getItems().get(ResourceType.IRON));
            assertEquals(Integer.valueOf(40), foundInv.get().getItems().get(ResourceType.TREE));

            recProvider.saveRecord(rec);
            Optional<Recipe> foundRec = recProvider.getRecordById(id);
            assertTrue(foundRec.isPresent());
            assertEquals(Integer.valueOf(2), foundRec.get().getInput().get(ResourceType.TREE));
            assertEquals(Integer.valueOf(4), foundRec.get().getOutput().get(ResourceType.BOARDS));
        } finally {
            if (invProvider.getRecordById(id).isPresent()) invProvider.deleteRecord(inv);
            if (recProvider.getRecordById(id).isPresent()) recProvider.deleteRecord(rec);
        }
    }

    private void restoreProperty(String key, String prevValue) {
        if (prevValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, prevValue);
        }
    }
}
