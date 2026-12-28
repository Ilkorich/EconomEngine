package ru.sfedu.engine.api.csv;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.TestBase;
import ru.sfedu.engine.exception.DataProviderException;
import ru.sfedu.engine.history.IMongoRepository;
import ru.sfedu.engine.history.MongoRepository;
import ru.sfedu.engine.model.Inventory;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.ResourceType;
import static org.junit.Assert.*;

public class DataProviderCsvTest extends TestBase {

    private Path tempDir;
    private Path csvFile;
    private IMongoRepository historyRepo;
    private DataProviderCsv<Player> provider;

    @Before
    public void setUp() throws Exception {
        //tempDir = Files.createTempDirectory("csv-provider-test");
        //Files.createTempDirectory("tempDir");
        tempDir = Files.createTempDirectory("csv-provider-test");
        //tempDir = java.nio.file.Paths.get("data/csv_test");
        Files.createTempDirectory("tempDir");
        csvFile = tempDir.resolve("players.csv");
        historyRepo = new MongoRepository(
                Constants.DEFAULT_DB_URL,
                Constants.DEFAULT_DB_NAME,
                "history_test"
        );
        provider = new DataProviderCsv<>(Player.class, csvFile.toString(), historyRepo);
    }

    @After
    public void tearDown() {
        if (provider != null) {
            provider.close();
        }
        if (historyRepo != null) {
            historyRepo.close();
        }
        //deleteDirectoryRecursively(tempDir);
    }

    @Test
    public void testInitDataSourcePositive() {
        provider.initDataSource();
        assertTrue(Files.exists(csvFile));
        assertTrue(provider.getAll().isEmpty());
    }

    @Test(expected = DataProviderException.class)
    public void testInitDataSourceNegative() {
        DataProviderCsv<Player> badProvider =
                new DataProviderCsv<>(Player.class, tempDir.toString(), historyRepo);
        badProvider.initDataSource();
    }

    @Test
    public void testValidateFilePositive() {
        provider.initDataSource();
        provider.saveRecord(createTestPlayer(1L, 1L, "Ivan", 100.0));
        long count = provider.validateFile(csvFile.toString());
        assertEquals(1L, count);
    }

    @Test(expected = DataProviderException.class)
    public void testValidateFileNegative() {
        provider.validateFile(tempDir.resolve("missing.csv").toString());
    }

    @Test
    public void testSaveRecordPositive() {
        provider.initDataSource();
        Player p = createTestPlayer(1L, 1L, "Ivan", 100.0);
        provider.saveRecord(p);

        p.setName("Petr");
        p.setMoney(250.0);
        provider.saveRecord(p);

        assertEquals(1, provider.getAll().size());
        Optional<Player> updated = provider.getRecordById(1L);
        assertTrue(updated.isPresent());
        assertEquals("Petr", updated.get().getName());
        assertEquals(250.0, updated.get().getMoney(), 0.0001);
    }

    @Test(expected = DataProviderException.class)
    public void testSaveRecordNegative() {
        provider.initDataSource();
        provider.saveRecord(null);
    }

    @Test
    public void testGetRecordByIdPositive() {
        provider.initDataSource();
        provider.saveRecord(createTestPlayer(2L, 1L, "Anna", 300.0));

        Optional<Player> found = provider.getRecordById(2L);
        assertTrue(found.isPresent());
        assertEquals("Anna", found.get().getName());
    }

    @Test
    public void testGetRecordByIdNotFound() {
        provider.initDataSource();
        Optional<Player> found = provider.getRecordById(999L);
        assertTrue(found.isEmpty());
    }

    @Test(expected = DataProviderException.class)
    public void testGetRecordByIdNegative() {
        provider.initDataSource();
        provider.getRecordById(-5L);
    }

    @Test
    public void testDeleteRecordPositive() {
        provider.initDataSource();
        Player p = createTestPlayer(3L, 1L, "Olga", 150.0);
        provider.saveRecord(p);

        provider.deleteRecord(p);
        assertTrue(provider.getRecordById(3L).isEmpty());
        assertTrue(provider.getAll().isEmpty());
    }

    @Test(expected = DataProviderException.class)
    public void testDeleteRecordNegative() {
        provider.initDataSource();
        Player ghost = createTestPlayer(777L, 1L, "Ghost", 0.0);
        provider.deleteRecord(ghost);
    }

    @Test
    public void testGetAllPositive() {
        provider.initDataSource();
        provider.saveRecord(createTestPlayer(1L, 1L, "Ivan", 100.0));
        provider.saveRecord(createTestPlayer(2L, 1L, "Anna", 200.0));

        List<Player> all = provider.getAll();
        assertEquals(2, all.size());
    }

    @Test
    public void testGetAllNegative() {
        provider.initDataSource();
        assertTrue(provider.getAll().isEmpty());
    }

    @Test
    public void testComplexEntityWithMapPositive() {
        Path invFile = tempDir.resolve("inventories.csv");
        DataProviderCsv<Inventory> invProvider =
                new DataProviderCsv<>(Inventory.class, invFile.toString(), historyRepo);
        invProvider.initDataSource();

        Inventory inv = createTestInventory(1L, 10L);
        invProvider.saveRecord(inv);

        DataProviderCsv<Inventory> reloaded =
                new DataProviderCsv<>(Inventory.class, invFile.toString(), historyRepo);
        reloaded.initDataSource();

        Optional<Inventory> found = reloaded.getRecordById(1L);
        assertTrue(found.isPresent());
        assertEquals(Integer.valueOf(15), found.get().getItems().get(ResourceType.IRON));
        assertEquals(Integer.valueOf(40), found.get().getItems().get(ResourceType.TREE));
    }
}