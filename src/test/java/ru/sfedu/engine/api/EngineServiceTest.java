package ru.sfedu.engine.api;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.TestBase;
import ru.sfedu.engine.history.IMongoRepository;
import ru.sfedu.engine.history.MongoRepository;
import ru.sfedu.engine.model.Building;
import ru.sfedu.engine.model.BuildingType;
import ru.sfedu.engine.model.GameSession;
import ru.sfedu.engine.model.Goal;
import ru.sfedu.engine.model.GoalType;
import ru.sfedu.engine.model.Inventory;
import ru.sfedu.engine.model.Market;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.ResourcePool;
import ru.sfedu.engine.model.ResourceType;
import ru.sfedu.engine.model.TradeOffer;
import ru.sfedu.engine.model.TradeStatus;
import ru.sfedu.engine.model.Worker;
import ru.sfedu.engine.model.WorkerRole;
import static org.junit.Assert.*;

public class EngineServiceTest extends TestBase {

    private Path tempDir;
    private IMongoRepository historyRepo;
    private DataProviderFactory factory;
    private EngineService service;

    @Before
    public void setUp() throws Exception {
        tempDir = Files.createTempDirectory("engine-service-test");
        historyRepo = new MongoRepository(
                Constants.DEFAULT_DB_URL,
                Constants.DEFAULT_DB_NAME,
                "history_test"
        );
        factory = new DataProviderFactory(DataProviderFactory.TYPE_CSV, tempDir, historyRepo);
        service = new EngineService(factory);

        // Инициализация базового игрового мира для каждого теста
        service.getSessionProvider().saveRecord(createTestSession(1L));
        service.getPlayerProvider().saveRecord(createTestPlayer(1L, 1L, "Ivan", 1000.0));
        service.getPlayerProvider().saveRecord(createTestPlayer(2L, 1L, "Anna", 1000.0));
        service.getInventoryProvider().saveRecord(createTestInventory(1L, 1L));
        service.getInventoryProvider().saveRecord(createTestInventory(2L, 2L));
        service.getMarketProvider().saveRecord(createTestMarket(1L, 1L));
        service.getResourcePoolProvider().saveRecord(createTestResourcePool(1L, 1L));
        service.getRecipeProvider().saveRecord(createTestRecipe(1L, 1L));
    }

    @After
    public void tearDown() {
        if (service != null) {
            service.close();
        }
        if (factory != null) {
            factory.close();
        }
        if (historyRepo != null) {
            historyRepo.close();
        }
        deleteDirectoryRecursively(tempDir);
    }

    // 1. mineResources
    @Test
    public void testMineResourcesPositive() {
        Optional<Inventory> result = service.mineResources(1L, 1L, ResourceType.IRON, 10);
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(25), result.get().getItems().get(ResourceType.IRON));
        assertEquals(Integer.valueOf(490),
                service.viewWorldResources(1L).get().getRemainingResources().get(ResourceType.IRON));
    }

    @Test
    public void testMineResourcesNegative() {
        assertTrue(service.mineResources(1L, 1L, ResourceType.IRON, 9999).isEmpty());
    }

    // 2. processResources
    @Test
    public void testProcessResourcesPositive() {
        Optional<Inventory> result = service.processResources(1L, 1L, 1L);
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(38), result.get().getItems().get(ResourceType.TREE));
        assertEquals(Integer.valueOf(4), result.get().getItems().get(ResourceType.BOARDS));
    }

    @Test
    public void testProcessResourcesNegative() {
        assertTrue(service.processResources(1L, 1L, 999L).isEmpty());
    }

    // 3. buyResources
    @Test
    public void testBuyResourcesPositive() {
        Optional<Player> result = service.buyResources(1L, 1L, ResourceType.IRON, 2);
        assertTrue(result.isPresent());
        assertEquals(975.0, result.get().getMoney(), 0.001);
        assertEquals(Integer.valueOf(17),
                service.getInventoryProvider().getRecordById(1L).get().getItems().get(ResourceType.IRON));
    }

    @Test
    public void testBuyResourcesNegative() {
        assertTrue(service.buyResources(1L, 1L, ResourceType.GOLD, 100).isEmpty());
    }

    // 4. sellResources
    @Test
    public void testSellResourcesPositive() {
        Optional<Player> result = service.sellResources(1L, 1L, ResourceType.IRON, 5);
        assertTrue(result.isPresent());
        assertEquals(1062.5, result.get().getMoney(), 0.001);
        assertEquals(Integer.valueOf(10),
                service.getInventoryProvider().getRecordById(1L).get().getItems().get(ResourceType.IRON));
    }

    @Test
    public void testSellResourcesNegative() {
        assertTrue(service.sellResources(1L, 1L, ResourceType.IRON, 500).isEmpty());
    }

    // 5. updateMarketPrices
    @Test
    public void testUpdateMarketPricesPositive() {
        Optional<Market> updated = service.updateMarketPrices(1L, ResourceType.IRON, 5, true);
        assertTrue(updated.isPresent());
        assertEquals(13.75, updated.get().getPrices().get(ResourceType.IRON), 0.001);
    }

    @Test
    public void testUpdateMarketPricesNegative() {
        assertTrue(service.updateMarketPrices(1L, null, 5, true).isEmpty());
    }

    // 6. sendTradeOffer
    @Test
    public void testSendTradeOfferPositive() {
        Optional<TradeOffer> offer = service.sendTradeOffer(
                1L, 1L, 2L, ResourceType.IRON, 5, ResourceType.TREE, 10);
        assertTrue(offer.isPresent());
        assertEquals(TradeStatus.PENDING, offer.get().getStatus());
    }

    @Test
    public void testSendTradeOfferNegative() {
        assertTrue(service.sendTradeOffer(
                1L, 1L, 1L, ResourceType.IRON, 5, ResourceType.TREE, 10).isEmpty());
    }

    // 7. acceptTradeOffer
    @Test
    public void testAcceptTradeOfferPositive() {
        service.sendTradeOffer(1L, 1L, 2L, ResourceType.IRON, 5, ResourceType.TREE, 10);
        Optional<TradeOffer> accepted = service.acceptTradeOffer(1L);
        assertTrue(accepted.isPresent());
        assertEquals(TradeStatus.ACCEPTED, accepted.get().getStatus());
        assertEquals(Integer.valueOf(10),
                service.getInventoryProvider().getRecordById(1L).get().getItems().get(ResourceType.IRON));
        assertEquals(Integer.valueOf(20),
                service.getInventoryProvider().getRecordById(2L).get().getItems().get(ResourceType.IRON));
    }

    @Test
    public void testAcceptTradeOfferNegative() {
        assertTrue(service.acceptTradeOffer(999L).isEmpty());
    }

    // 8. declineTradeOffer
    @Test
    public void testDeclineTradeOfferPositive() {
        service.sendTradeOffer(2L, 1L, 2L, ResourceType.IRON, 5, ResourceType.TREE, 10);
        Optional<TradeOffer> declined = service.declineTradeOffer(2L);
        assertTrue(declined.isPresent());
        assertEquals(TradeStatus.DECLINED, declined.get().getStatus());
    }

    @Test
    public void testDeclineTradeOfferNegative() {
        assertTrue(service.declineTradeOffer(999L).isEmpty());
    }

    // 9. hireWorker
    @Test
    public void testHireWorkerPositive() {
        Optional<Worker> worker = service.hireWorker(1L, 1L, WorkerRole.MINER, 50.0, 2.0);
        assertTrue(worker.isPresent());
        assertEquals(1, worker.get().getQualificationLevel());
        assertEquals(950.0, service.getPlayerProvider().getRecordById(1L).get().getMoney(), 0.001);
    }

    @Test
    public void testHireWorkerNegative() {
        assertTrue(service.hireWorker(1L, 1L, WorkerRole.MINER, 5000.0, 2.0).isEmpty());
    }

    // 10. upgradeWorkerQualification
    @Test
    public void testUpgradeWorkerQualificationPositive() {
        service.hireWorker(1L, 1L, WorkerRole.MINER, 50.0, 2.0);
        Optional<Worker> upgraded = service.upgradeWorkerQualification(1L, 100.0);
        assertTrue(upgraded.isPresent());
        assertEquals(2, upgraded.get().getQualificationLevel());
        assertEquals(2.4, upgraded.get().getProductivity(), 0.001);
    }

    @Test
    public void testUpgradeWorkerQualificationNegative() {
        assertTrue(service.upgradeWorkerQualification(999L, 100.0).isEmpty());
    }

    // 11. fireWorker
    @Test
    public void testFireWorkerPositive() {
        service.hireWorker(1L, 1L, WorkerRole.BUILDER, 50.0, 1.5);
        assertTrue(service.fireWorker(1L));
        assertTrue(service.getWorkerProvider().getRecordById(1L).isEmpty());
    }

    @Test
    public void testFireWorkerNegative() {
        assertFalse(service.fireWorker(999L));
    }

    // 12. buildStructure
    @Test
    public void testBuildStructurePositive() {
        Optional<Building> building = service.buildStructure(1L, 1L, BuildingType.MINE, 200.0);
        assertTrue(building.isPresent());
        assertEquals(1, building.get().getLevel());
        assertEquals(800.0, service.getPlayerProvider().getRecordById(1L).get().getMoney(), 0.001);
    }

    @Test
    public void testBuildStructureNegative() {
        assertTrue(service.buildStructure(1L, 1L, BuildingType.MINE, 5000.0).isEmpty());
    }

    // 13. upgradeBuilding
    @Test
    public void testUpgradeBuildingPositive() {
        service.buildStructure(1L, 1L, BuildingType.SAWMILL, 200.0);
        Optional<Building> upgraded = service.upgradeBuilding(1L, 150.0);
        assertTrue(upgraded.isPresent());
        assertEquals(2, upgraded.get().getLevel());
        assertEquals(3, upgraded.get().getWorkerSlots());
        assertEquals(150, upgraded.get().getStorageCapacity());
    }

    @Test
    public void testUpgradeBuildingNegative() {
        assertTrue(service.upgradeBuilding(999L, 150.0).isEmpty());
    }

    // 14. demolishBuilding
    @Test
    public void testDemolishBuildingPositive() {
        service.buildStructure(1L, 1L, BuildingType.HOUSE, 100.0);
        assertTrue(service.demolishBuilding(1L));
        assertTrue(service.getBuildingProvider().getRecordById(1L).isEmpty());
    }

    @Test
    public void testDemolishBuildingNegative() {
        assertFalse(service.demolishBuilding(999L));
    }

    // 15. selectGoal
    @Test
    public void testSelectGoalPositive() {
        Optional<Goal> goal = service.selectGoal(1L, 1L, GoalType.ACCUMULATED_MONEY, 5000.0, "MONEY");
        assertTrue(goal.isPresent());
        assertEquals(GoalType.ACCUMULATED_MONEY, goal.get().getType());
    }

    @Test
    public void testSelectGoalNegative() {
        assertTrue(service.selectGoal(1L, 999L, GoalType.ACCUMULATED_MONEY, 5000.0, "MONEY").isEmpty());
    }

    // 16. finishSession
    @Test
    public void testFinishSessionPositive() {
        Optional<GameSession> finished = service.finishSession(1L);
        assertTrue(finished.isPresent());
        assertFalse(finished.get().isActive());
    }

    @Test
    public void testFinishSessionNegative() {
        service.finishSession(1L);
        assertTrue(service.finishSession(1L).isEmpty());
    }

    // 17. viewPlayerAssets
    @Test
    public void testViewPlayerAssetsPositive() {
        String report = service.viewPlayerAssets(1L);
        assertFalse(report.isEmpty());
        assertTrue(report.contains("Ivan"));
    }

    @Test
    public void testViewPlayerAssetsNegative() {
        assertTrue(service.viewPlayerAssets(999L).isEmpty());
    }

    // 18. viewWorldResources
    @Test
    public void testViewWorldResourcesPositive() {
        Optional<ResourcePool> pool = service.viewWorldResources(1L);
        assertTrue(pool.isPresent());
        assertEquals(Integer.valueOf(500), pool.get().getRemainingResources().get(ResourceType.IRON));
    }

    @Test
    public void testViewWorldResourcesNegative() {
        assertTrue(service.viewWorldResources(999L).isEmpty());
    }

    // 19. viewDevelopmentStats
    @Test
    public void testViewDevelopmentStatsPositive() {
        String stats = service.viewDevelopmentStats(1L);
        assertFalse(stats.isEmpty());
        assertTrue(stats.contains("players=2"));
    }

    @Test
    public void testViewDevelopmentStatsNegative() {
        assertTrue(service.viewDevelopmentStats(999L).isEmpty());
    }

    // 20. viewResourceConsumptionStats
    @Test
    public void testViewResourceConsumptionStatsPositive() {
        String stats = service.viewResourceConsumptionStats(1L);
        assertFalse(stats.isEmpty());
        assertTrue(stats.contains("worldRemaining=700"));
    }

    @Test
    public void testViewResourceConsumptionStatsNegative() {
        assertTrue(service.viewResourceConsumptionStats(999L).isEmpty());
    }
}
