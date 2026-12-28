package ru.sfedu.engine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import ru.sfedu.engine.model.Building;
import ru.sfedu.engine.model.BuildingType;
import ru.sfedu.engine.model.GameSession;
import ru.sfedu.engine.model.Goal;
import ru.sfedu.engine.model.GoalType;
import ru.sfedu.engine.model.Inventory;
import ru.sfedu.engine.model.Market;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.Recipe;
import ru.sfedu.engine.model.ResourcePool;
import ru.sfedu.engine.model.ResourceType;
import ru.sfedu.engine.model.TradeOffer;
import ru.sfedu.engine.model.TradeStatus;
import ru.sfedu.engine.model.Worker;
import ru.sfedu.engine.model.WorkerRole;

/**
 * Базовый класс для модульных тестов, содержащий фабричные методы создания тестовых сущностей.
 */
public abstract class TestBase {

    protected GameSession createTestSession(long id) {
        GameSession session = new GameSession();
        session.setId(id);
        session.setActive(true);
        return session;
    }

    protected Player createTestPlayer(long id, long sessionId, String name, double money) {
        Player player = new Player();
        player.setId(id);
        player.setSessionId(sessionId);
        player.setName(name);
        player.setMoney(money);
        return player;
    }

    protected Building createTestBuilding(long id, long playerId, BuildingType type) {
        Building building = new Building();
        building.setId(id);
        building.setPlayerId(playerId);
        building.setType(type);
        building.setLevel(1);
        building.setWorkerSlots(3);
        building.setCareBuilding(15.5);
        building.setStorageCapacity(100);
        return building;
    }

    protected Worker createTestWorker(long id, long playerId, Long buildingId, WorkerRole role) {
        Worker worker = new Worker();
        worker.setId(id);
        worker.setPlayerId(playerId);
        worker.setIdPlaceOfWork(buildingId);
        worker.setRole(role);
        worker.setQualificationLevel(2);
        worker.setSalary(25.0);
        worker.setProductivity(1.5);
        worker.setWork(buildingId != null);
        return worker;
    }

    protected Goal createTestGoal(long id, long playerId) {
        Goal goal = new Goal();
        goal.setId(id);
        goal.setPlayerId(playerId);
        goal.setType(GoalType.ACCUMULATED_MONEY);
        goal.setTargetValue(1000.0);
        goal.setTargetEntity("MONEY");
        return goal;
    }

    protected Inventory createTestInventory(long id, long playerId) {
        Inventory inventory = new Inventory();
        inventory.setId(id);
        inventory.setPlayerId(playerId);
        Map<ResourceType, Integer> items = new HashMap<>();
        items.put(ResourceType.IRON, 15);
        items.put(ResourceType.TREE, 40);
        inventory.setItems(items);
        return inventory;
    }

    protected Market createTestMarket(long id, long sessionId) {
        Market market = new Market();
        market.setId(id);
        market.setSessionId(sessionId);
        Map<ResourceType, Double> prices = new HashMap<>();
        prices.put(ResourceType.IRON, 12.5);
        prices.put(ResourceType.GOLD, 95.0);
        prices.put(ResourceType.TREE, 3.0);
        market.setPrices(prices);
        return market;
    }

    protected ResourcePool createTestResourcePool(long id, long sessionId) {
        ResourcePool pool = new ResourcePool();
        pool.setId(id);
        pool.setSessionId(sessionId);
        Map<ResourceType, Integer> resources = new HashMap<>();
        resources.put(ResourceType.IRON, 500);
        resources.put(ResourceType.OIL, 200);
        pool.setRemainingResources(resources);
        return pool;
    }

    protected Recipe createTestRecipe(long id, long sessionId) {
        Recipe recipe = new Recipe();
        recipe.setId(id);
        recipe.setSessionId(sessionId);
        Map<ResourceType, Integer> input = new HashMap<>();
        input.put(ResourceType.TREE, 2);
        Map<ResourceType, Integer> output = new HashMap<>();
        output.put(ResourceType.BOARDS, 4);
        recipe.setInput(input);
        recipe.setOutput(output);
        return recipe;
    }

    protected TradeOffer createTestTradeOffer(long id, long senderId, long receiverId) {
        TradeOffer offer = new TradeOffer();
        offer.setId(id);
        offer.setSenderPlayerId(senderId);
        offer.setReceiverPlayerId(receiverId);
        offer.setStatus(TradeStatus.PENDING);
        Map<ResourceType, Integer> offered = new HashMap<>();
        offered.put(ResourceType.IRON, 5);
        Map<ResourceType, Integer> requested = new HashMap<>();
        requested.put(ResourceType.TREE, 20);
        offer.setOfferedResources(offered);
        offer.setRequestedResources(requested);
        return offer;
    }

    protected void deleteDirectoryRecursively(Path dir) {
        if (dir == null || Files.notExists(dir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }
}
