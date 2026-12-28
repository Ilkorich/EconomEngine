package ru.sfedu.engine.api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.model.*;

/**
 * Основная реализация бизнес-логики «Экономического движка» поверх выбранного источника данных.
 */
public class EngineService implements IEngineApi {

    private static final Logger log = LogManager.getLogger(EngineService.class);
    private static final double PRICE_STEP_PERCENT = 0.02;
    private static final double MIN_MARKET_PRICE = 0.1;

    private final DataProviderFactory factory;
    private final boolean ownFactory;

    private final IDataProvider<GameSession> sessionProvider;
    private final IDataProvider<Player> playerProvider;
    private final IDataProvider<Building> buildingProvider;
    private final IDataProvider<Worker> workerProvider;
    private final IDataProvider<Goal> goalProvider;
    private final IDataProvider<Inventory> inventoryProvider;
    private final IDataProvider<Market> marketProvider;
    private final IDataProvider<ResourcePool> resourcePoolProvider;
    private final IDataProvider<Recipe> recipeProvider;
    private final IDataProvider<TradeOffer> tradeOfferProvider;

    public EngineService(String providerType) {
        this(new DataProviderFactory(providerType), true);
    }

    public EngineService(DataProviderFactory factory) {
        this(factory, false);
    }

    private EngineService(DataProviderFactory factory, boolean ownFactory) {
        this.factory = factory;
        this.ownFactory = ownFactory;
        this.sessionProvider = factory.createProvider(GameSession.class);
        this.playerProvider = factory.createProvider(Player.class);
        this.buildingProvider = factory.createProvider(Building.class);
        this.workerProvider = factory.createProvider(Worker.class);
        this.goalProvider = factory.createProvider(Goal.class);
        this.inventoryProvider = factory.createProvider(Inventory.class);
        this.marketProvider = factory.createProvider(Market.class);
        this.resourcePoolProvider = factory.createProvider(ResourcePool.class);
        this.recipeProvider = factory.createProvider(Recipe.class);
        this.tradeOfferProvider = factory.createProvider(TradeOffer.class);
        log.info("EngineService[0]: Initialized with provider={}", factory.getProviderType());
    }

    public IDataProvider<GameSession> getSessionProvider() { return sessionProvider; }
    public IDataProvider<Player> getPlayerProvider() { return playerProvider; }
    public IDataProvider<Building> getBuildingProvider() { return buildingProvider; }
    public IDataProvider<Worker> getWorkerProvider() { return workerProvider; }
    public IDataProvider<Goal> getGoalProvider() { return goalProvider; }
    public IDataProvider<Inventory> getInventoryProvider() { return inventoryProvider; }
    public IDataProvider<Market> getMarketProvider() { return marketProvider; }
    public IDataProvider<ResourcePool> getResourcePoolProvider() { return resourcePoolProvider; }
    public IDataProvider<Recipe> getRecipeProvider() { return recipeProvider; }
    public IDataProvider<TradeOffer> getTradeOfferProvider() { return tradeOfferProvider; }

    private Optional<Inventory> findInventoryByPlayer(long playerId) {
        return inventoryProvider.getAll().stream()
                .filter(inv -> inv.getPlayerId() == playerId)
                .findFirst();
    }

    private Optional<Market> findMarketBySession(long sessionId) {
        return marketProvider.getAll().stream()
                .filter(m -> m.getSessionId() == sessionId)
                .findFirst();
    }

    private Optional<ResourcePool> findPoolBySession(long sessionId) {
        return resourcePoolProvider.getAll().stream()
                .filter(rp -> rp.getSessionId() == sessionId)
                .findFirst();
    }

    private boolean isSessionActive(long sessionId) {
        return sessionProvider.getRecordById(sessionId)
                .map(GameSession::isActive)
                .orElse(false);
    }

    @Override
    public Optional<Inventory> mineResources(long sessionId, long playerId, ResourceType resourceType, int amount) {
        log.debug("mineResources[1]: session={}, player={}, resource={}, amount={}",
                sessionId, playerId, resourceType, amount);
        try {
            if (resourceType == null || amount <= 0 || !isSessionActive(sessionId)) {
                log.error("mineResources[2]: Invalid arguments or inactive session");
                return Optional.empty();
            }
            Optional<ResourcePool> poolOpt = findPoolBySession(sessionId);
            Optional<Inventory> invOpt = findInventoryByPlayer(playerId);
            if (poolOpt.isEmpty() || invOpt.isEmpty()) {
                log.error("mineResources[3]: ResourcePool or Inventory not found");
                return Optional.empty();
            }

            ResourcePool pool = poolOpt.get();
            int available = pool.getRemainingResources().getOrDefault(resourceType, 0);
            if (available < amount) {
                log.error("mineResources[4]: Not enough {} in pool (available={}, requested={})",
                        resourceType, available, amount);
                return Optional.empty();
            }

            pool.getRemainingResources().put(resourceType, available - amount);
            resourcePoolProvider.saveRecord(pool);

            Inventory inv = invOpt.get();
            inv.getItems().merge(resourceType, amount, Integer::sum);
            inventoryProvider.saveRecord(inv);

            log.info("mineResources[5]: Player {} mined {} of {}", playerId, amount, resourceType);
            return Optional.of(inv);
        } catch (Exception ex) {
            log.error("mineResources[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Inventory> processResources(long sessionId, long playerId, long recipeId) {
        log.debug("processResources[1]: session={}, player={}, recipe={}", sessionId, playerId, recipeId);
        try {
            if (!isSessionActive(sessionId)) {
                log.error("processResources[2]: Session {} is not active", sessionId);
                return Optional.empty();
            }
            Optional<Recipe> recipeOpt = recipeProvider.getRecordById(recipeId);
            Optional<Inventory> invOpt = findInventoryByPlayer(playerId);
            if (recipeOpt.isEmpty() || invOpt.isEmpty()) {
                log.error("processResources[3]: Recipe or Inventory not found");
                return Optional.empty();
            }

            Recipe recipe = recipeOpt.get();
            if (recipe.getSessionId() != sessionId || recipe.getInput().isEmpty()) {
                log.error("processResources[4]: Recipe does not belong to session or has empty input");
                return Optional.empty();
            }

            Inventory inv = invOpt.get();
            boolean hasAllInputs = recipe.getInput().entrySet().stream()
                    .allMatch(e -> inv.getItems().getOrDefault(e.getKey(), 0) >= e.getValue());
            if (!hasAllInputs) {
                log.error("processResources[5]: Player {} lacks required resources for recipe {}", playerId, recipeId);
                return Optional.empty();
            }

            recipe.getInput().forEach((res, qty) -> inv.getItems().merge(res, -qty, Integer::sum));
            recipe.getOutput().forEach((res, qty) -> inv.getItems().merge(res, qty, Integer::sum));
            inventoryProvider.saveRecord(inv);

            log.info("processResources[6]: Player {} processed recipe {}", playerId, recipeId);
            return Optional.of(inv);
        } catch (Exception ex) {
            log.error("processResources[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Player> buyResources(long sessionId, long playerId, ResourceType resourceType, int amount) {
        log.debug("buyResources[1]: session={}, player={}, resource={}, amount={}",
                sessionId, playerId, resourceType, amount);
        try {
            if (resourceType == null || amount <= 0 || !isSessionActive(sessionId)) {
                log.error("buyResources[2]: Invalid arguments or inactive session");
                return Optional.empty();
            }
            Optional<Player> playerOpt = playerProvider.getRecordById(playerId);
            Optional<Inventory> invOpt = findInventoryByPlayer(playerId);
            Optional<Market> marketOpt = findMarketBySession(sessionId);
            if (playerOpt.isEmpty() || invOpt.isEmpty() || marketOpt.isEmpty()) {
                log.error("buyResources[3]: Player, Inventory or Market not found");
                return Optional.empty();
            }

            Market market = marketOpt.get();
            Double unitPrice = market.getPrices().get(resourceType);
            if (unitPrice == null || unitPrice <= 0) {
                log.error("buyResources[4]: Resource {} not priced on market", resourceType);
                return Optional.empty();
            }

            Player player = playerOpt.get();
            double totalCost = unitPrice * amount;
            if (player.getMoney() < totalCost) {
                log.error("buyResources[5]: Insufficient funds (balance={}, cost={})", player.getMoney(), totalCost);
                return Optional.empty();
            }

            player.setMoney(player.getMoney() - totalCost);
            playerProvider.saveRecord(player);

            Inventory inv = invOpt.get();
            inv.getItems().merge(resourceType, amount, Integer::sum);
            inventoryProvider.saveRecord(inv);

            updateMarketPrices(sessionId, resourceType, amount, true);
            log.info("buyResources[6]: Player {} bought {} {} for {}", playerId, amount, resourceType, totalCost);
            return Optional.of(player);
        } catch (Exception ex) {
            log.error("buyResources[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Player> sellResources(long sessionId, long playerId, ResourceType resourceType, int amount) {
        log.debug("sellResources[1]: session={}, player={}, resource={}, amount={}",
                sessionId, playerId, resourceType, amount);
        try {
            if (resourceType == null || amount <= 0 || !isSessionActive(sessionId)) {
                log.error("sellResources[2]: Invalid arguments or inactive session");
                return Optional.empty();
            }
            Optional<Player> playerOpt = playerProvider.getRecordById(playerId);
            Optional<Inventory> invOpt = findInventoryByPlayer(playerId);
            Optional<Market> marketOpt = findMarketBySession(sessionId);
            if (playerOpt.isEmpty() || invOpt.isEmpty() || marketOpt.isEmpty()) {
                log.error("sellResources[3]: Player, Inventory or Market not found");
                return Optional.empty();
            }

            Inventory inv = invOpt.get();
            int available = inv.getItems().getOrDefault(resourceType, 0);
            if (available < amount) {
                log.error("sellResources[4]: Not enough {} in inventory", resourceType);
                return Optional.empty();
            }

            Double unitPrice = marketOpt.get().getPrices().get(resourceType);
            if (unitPrice == null || unitPrice <= 0) {
                log.error("sellResources[5]: Resource {} not priced on market", resourceType);
                return Optional.empty();
            }

            double revenue = unitPrice * amount;
            inv.getItems().put(resourceType, available - amount);
            inventoryProvider.saveRecord(inv);

            Player player = playerOpt.get();
            player.setMoney(player.getMoney() + revenue);
            playerProvider.saveRecord(player);

            updateMarketPrices(sessionId, resourceType, amount, false);
            log.info("sellResources[6]: Player {} sold {} {} for {}", playerId, amount, resourceType, revenue);
            return Optional.of(player);
        } catch (Exception ex) {
            log.error("sellResources[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Market> updateMarketPrices(long sessionId, ResourceType resourceType, int deltaAmount, boolean isPurchase) {
        log.debug("updateMarketPrices[1]: session={}, resource={}, delta={}, purchase={}",
                sessionId, resourceType, deltaAmount, isPurchase);
        try {
            if (resourceType == null || deltaAmount <= 0) {
                log.error("updateMarketPrices[2]: Invalid arguments");
                return Optional.empty();
            }
            Optional<Market> marketOpt = findMarketBySession(sessionId);
            if (marketOpt.isEmpty()) {
                log.error("updateMarketPrices[3]: Market not found for session {}", sessionId);
                return Optional.empty();
            }

            Market market = marketOpt.get();
            Double currentPrice = market.getPrices().get(resourceType);
            if (currentPrice == null) {
                log.error("updateMarketPrices[4]: Resource {} not found on market", resourceType);
                return Optional.empty();
            }

            double factor = isPurchase
                    ? (1.0 + PRICE_STEP_PERCENT * deltaAmount)
                    : Math.max(0.1, 1.0 - PRICE_STEP_PERCENT * deltaAmount);
            double newPrice = Math.max(MIN_MARKET_PRICE, Math.round(currentPrice * factor * 100.0) / 100.0);
            market.getPrices().put(resourceType, newPrice);
            marketProvider.saveRecord(market);

            log.info("updateMarketPrices[5]: Price of {} changed {} -> {}", resourceType, currentPrice, newPrice);
            return Optional.of(market);
        } catch (Exception ex) {
            log.error("updateMarketPrices[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<TradeOffer> sendTradeOffer(
            long offerId,
            long senderPlayerId,
            long receiverPlayerId,
            ResourceType offeredType,
            int offeredQty,
            ResourceType requestedType,
            int requestedQty) {
        log.debug("sendTradeOffer[1]: id={}, sender={}, receiver={}", offerId, senderPlayerId, receiverPlayerId);
        try {
            if (offerId <= 0 || senderPlayerId == receiverPlayerId
                    || offeredType == null || requestedType == null
                    || offeredQty <= 0 || requestedQty <= 0) {
                log.error("sendTradeOffer[2]: Invalid trade offer parameters");
                return Optional.empty();
            }
            if (playerProvider.getRecordById(senderPlayerId).isEmpty()
                    || playerProvider.getRecordById(receiverPlayerId).isEmpty()) {
                log.error("sendTradeOffer[3]: Sender or receiver player not found");
                return Optional.empty();
            }

            TradeOffer offer = new TradeOffer();
            offer.setId(offerId);
            offer.setSenderPlayerId(senderPlayerId);
            offer.setReceiverPlayerId(receiverPlayerId);
            offer.setStatus(TradeStatus.PENDING);

            Map<ResourceType, Integer> offered = new HashMap<>();
            offered.put(offeredType, offeredQty);
            offer.setOfferedResources(offered);

            Map<ResourceType, Integer> requested = new HashMap<>();
            requested.put(requestedType, requestedQty);
            offer.setRequestedResources(requested);

            tradeOfferProvider.saveRecord(offer);
            log.info("sendTradeOffer[4]: Created TradeOffer id={}", offerId);
            return Optional.of(offer);
        } catch (Exception ex) {
            log.error("sendTradeOffer[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<TradeOffer> acceptTradeOffer(long offerId) {
        log.debug("acceptTradeOffer[1]: offerId={}", offerId);
        try {
            Optional<TradeOffer> offerOpt = tradeOfferProvider.getRecordById(offerId);
            if (offerOpt.isEmpty() || offerOpt.get().getStatus() != TradeStatus.PENDING) {
                log.error("acceptTradeOffer[2]: Offer not found or not PENDING");
                return Optional.empty();
            }

            TradeOffer offer = offerOpt.get();
            Optional<Inventory> senderInvOpt = findInventoryByPlayer(offer.getSenderPlayerId());
            Optional<Inventory> receiverInvOpt = findInventoryByPlayer(offer.getReceiverPlayerId());
            if (senderInvOpt.isEmpty() || receiverInvOpt.isEmpty()) {
                log.error("acceptTradeOffer[3]: Inventory missing for sender or receiver");
                return Optional.empty();
            }

            Inventory senderInv = senderInvOpt.get();
            Inventory receiverInv = receiverInvOpt.get();

            boolean senderHas = offer.getOfferedResources().entrySet().stream()
                    .allMatch(e -> senderInv.getItems().getOrDefault(e.getKey(), 0) >= e.getValue());
            boolean receiverHas = offer.getRequestedResources().entrySet().stream()
                    .allMatch(e -> receiverInv.getItems().getOrDefault(e.getKey(), 0) >= e.getValue());
            if (!senderHas || !receiverHas) {
                log.error("acceptTradeOffer[4]: Insufficient resources to complete trade {}", offerId);
                return Optional.empty();
            }

            offer.getOfferedResources().forEach((res, qty) -> {
                senderInv.getItems().merge(res, -qty, Integer::sum);
                receiverInv.getItems().merge(res, qty, Integer::sum);
            });
            offer.getRequestedResources().forEach((res, qty) -> {
                receiverInv.getItems().merge(res, -qty, Integer::sum);
                senderInv.getItems().merge(res, qty, Integer::sum);
            });

            inventoryProvider.saveRecord(senderInv);
            inventoryProvider.saveRecord(receiverInv);

            offer.setStatus(TradeStatus.ACCEPTED);
            tradeOfferProvider.saveRecord(offer);
            log.info("acceptTradeOffer[5]: Offer {} accepted", offerId);
            return Optional.of(offer);
        } catch (Exception ex) {
            log.error("acceptTradeOffer[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<TradeOffer> declineTradeOffer(long offerId) {
        log.debug("declineTradeOffer[1]: offerId={}", offerId);
        try {
            Optional<TradeOffer> offerOpt = tradeOfferProvider.getRecordById(offerId);
            if (offerOpt.isEmpty() || offerOpt.get().getStatus() != TradeStatus.PENDING) {
                log.error("declineTradeOffer[2]: Offer not found or not PENDING");
                return Optional.empty();
            }
            TradeOffer offer = offerOpt.get();
            offer.setStatus(TradeStatus.DECLINED);
            tradeOfferProvider.saveRecord(offer);
            log.info("declineTradeOffer[3]: Offer {} declined", offerId);
            return Optional.of(offer);
        } catch (Exception ex) {
            log.error("declineTradeOffer[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Worker> hireWorker(long workerId, long playerId, WorkerRole role, double salary, double productivity) {
        log.debug("hireWorker[1]: workerId={}, playerId={}, role={}", workerId, playerId, role);
        try {
            if (workerId <= 0 || role == null || salary < 0 || productivity <= 0) {
                log.error("hireWorker[2]: Invalid worker parameters");
                return Optional.empty();
            }
            Optional<Player> playerOpt = playerProvider.getRecordById(playerId);
            if (playerOpt.isEmpty() || playerOpt.get().getMoney() < salary) {
                log.error("hireWorker[3]: Player not found or insufficient funds for hiring");
                return Optional.empty();
            }

            Player player = playerOpt.get();
            player.setMoney(player.getMoney() - salary);
            playerProvider.saveRecord(player);

            Worker worker = new Worker();
            worker.setId(workerId);
            worker.setPlayerId(playerId);
            worker.setRole(role);
            worker.setQualificationLevel(1);
            worker.setSalary(salary);
            worker.setProductivity(productivity);
            worker.setWork(false);
            workerProvider.saveRecord(worker);

            log.info("hireWorker[4]: Worker {} hired by player {}", workerId, playerId);
            return Optional.of(worker);
        } catch (Exception ex) {
            log.error("hireWorker[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Worker> upgradeWorkerQualification(long workerId, double upgradeCost) {
        log.debug("upgradeWorkerQualification[1]: workerId={}, cost={}", workerId, upgradeCost);
        try {
            if (upgradeCost < 0) {
                log.error("upgradeWorkerQualification[2]: Negative upgrade cost");
                return Optional.empty();
            }
            Optional<Worker> workerOpt = workerProvider.getRecordById(workerId);
            if (workerOpt.isEmpty()) {
                log.error("upgradeWorkerQualification[3]: Worker {} not found", workerId);
                return Optional.empty();
            }
            Worker worker = workerOpt.get();
            Optional<Player> playerOpt = playerProvider.getRecordById(worker.getPlayerId());
            if (playerOpt.isEmpty() || playerOpt.get().getMoney() < upgradeCost) {
                log.error("upgradeWorkerQualification[4]: Player not found or insufficient funds");
                return Optional.empty();
            }

            Player player = playerOpt.get();
            player.setMoney(player.getMoney() - upgradeCost);
            playerProvider.saveRecord(player);

            worker.setQualificationLevel(worker.getQualificationLevel() + 1);
            worker.setProductivity(Math.round(worker.getProductivity() * 1.2 * 100.0) / 100.0);
            workerProvider.saveRecord(worker);

            log.info("upgradeWorkerQualification[5]: Worker {} upgraded to level {}",
                    workerId, worker.getQualificationLevel());
            return Optional.of(worker);
        } catch (Exception ex) {
            log.error("upgradeWorkerQualification[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public boolean fireWorker(long workerId) {
        log.debug("fireWorker[1]: workerId={}", workerId);
        try {
            Optional<Worker> workerOpt = workerProvider.getRecordById(workerId);
            if (workerOpt.isEmpty()) {
                log.error("fireWorker[2]: Worker {} not found", workerId);
                return false;
            }
            workerProvider.deleteRecord(workerOpt.get());
            log.info("fireWorker[3]: Worker {} fired", workerId);
            return true;
        } catch (Exception ex) {
            log.error("fireWorker[ERROR]: {}", ex.getMessage(), ex);
            return false;
        }
    }

    @Override
    public Optional<Building> buildStructure(long buildingId, long playerId, BuildingType type, double buildCost) {
        log.debug("buildStructure[1]: id={}, player={}, type={}, cost={}", buildingId, playerId, type, buildCost);
        try {
            if (buildingId <= 0 || type == null || buildCost < 0) {
                log.error("buildStructure[2]: Invalid building parameters");
                return Optional.empty();
            }
            Optional<Player> playerOpt = playerProvider.getRecordById(playerId);
            if (playerOpt.isEmpty() || playerOpt.get().getMoney() < buildCost) {
                log.error("buildStructure[3]: Player not found or insufficient funds");
                return Optional.empty();
            }

            Player player = playerOpt.get();
            player.setMoney(player.getMoney() - buildCost);
            playerProvider.saveRecord(player);

            Building building = new Building();
            building.setId(buildingId);
            building.setPlayerId(playerId);
            building.setType(type);
            building.setLevel(1);
            building.setWorkerSlots(2);
            building.setCareBuilding(buildCost * 0.1);
            building.setStorageCapacity(100);
            buildingProvider.saveRecord(building);

            log.info("buildStructure[4]: Built {} (id={}) for player {}", type, buildingId, playerId);
            return Optional.of(building);
        } catch (Exception ex) {
            log.error("buildStructure[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Building> upgradeBuilding(long buildingId, double upgradeCost) {
        log.debug("upgradeBuilding[1]: id={}, cost={}", buildingId, upgradeCost);
        try {
            if (upgradeCost < 0) {
                log.error("upgradeBuilding[2]: Negative upgrade cost");
                return Optional.empty();
            }
            Optional<Building> buildingOpt = buildingProvider.getRecordById(buildingId);
            if (buildingOpt.isEmpty()) {
                log.error("upgradeBuilding[3]: Building {} not found", buildingId);
                return Optional.empty();
            }

            Building building = buildingOpt.get();
            Optional<Player> playerOpt = playerProvider.getRecordById(building.getPlayerId());
            if (playerOpt.isEmpty() || playerOpt.get().getMoney() < upgradeCost) {
                log.error("upgradeBuilding[4]: Player not found or insufficient funds");
                return Optional.empty();
            }

            Player player = playerOpt.get();
            player.setMoney(player.getMoney() - upgradeCost);
            playerProvider.saveRecord(player);

            building.setLevel(building.getLevel() + 1);
            building.setWorkerSlots(building.getWorkerSlots() + 1);
            building.setStorageCapacity(building.getStorageCapacity() + 50);
            buildingProvider.saveRecord(building);

            log.info("upgradeBuilding[5]: Building {} upgraded to level {}", buildingId, building.getLevel());
            return Optional.of(building);
        } catch (Exception ex) {
            log.error("upgradeBuilding[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public boolean demolishBuilding(long buildingId) {
        log.debug("demolishBuilding[1]: id={}", buildingId);
        try {
            Optional<Building> buildingOpt = buildingProvider.getRecordById(buildingId);
            if (buildingOpt.isEmpty()) {
                log.error("demolishBuilding[2]: Building {} not found", buildingId);
                return false;
            }
            buildingProvider.deleteRecord(buildingOpt.get());
            log.info("demolishBuilding[3]: Building {} demolished", buildingId);
            return true;
        } catch (Exception ex) {
            log.error("demolishBuilding[ERROR]: {}", ex.getMessage(), ex);
            return false;
        }
    }

    @Override
    public Optional<Goal> selectGoal(long goalId, long playerId, GoalType goalType, double targetValue, String targetEntity) {
        log.debug("selectGoal[1]: id={}, player={}, type={}", goalId, playerId, goalType);
        try {
            if (goalId <= 0 || goalType == null || targetValue <= 0) {
                log.error("selectGoal[2]: Invalid goal parameters");
                return Optional.empty();
            }
            if (playerProvider.getRecordById(playerId).isEmpty()) {
                log.error("selectGoal[3]: Player {} not found", playerId);
                return Optional.empty();
            }

            Goal goal = new Goal();
            goal.setId(goalId);
            goal.setPlayerId(playerId);
            goal.setType(goalType);
            goal.setTargetValue(targetValue);
            goal.setTargetEntity(targetEntity);
            goalProvider.saveRecord(goal);

            log.info("selectGoal[4]: Goal {} selected for player {}", goalType, playerId);
            return Optional.of(goal);
        } catch (Exception ex) {
            log.error("selectGoal[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public Optional<GameSession> finishSession(long sessionId) {
        log.debug("finishSession[1]: sessionId={}", sessionId);
        try {
            Optional<GameSession> sessionOpt = sessionProvider.getRecordById(sessionId);
            if (sessionOpt.isEmpty() || !sessionOpt.get().isActive()) {
                log.error("finishSession[2]: Session {} not found or already inactive", sessionId);
                return Optional.empty();
            }
            GameSession session = sessionOpt.get();
            session.setActive(false);
            sessionProvider.saveRecord(session);
            log.info("finishSession[3]: Session {} finished", sessionId);
            return Optional.of(session);
        } catch (Exception ex) {
            log.error("finishSession[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public String viewPlayerAssets(long playerId) {
        log.debug("viewPlayerAssets[1]: playerId={}", playerId);
        try {
            Optional<Player> playerOpt = playerProvider.getRecordById(playerId);
            if (playerOpt.isEmpty()) {
                log.error("viewPlayerAssets[2]: Player {} not found", playerId);
                return "";
            }
            Player player = playerOpt.get();
            long buildingsCount = buildingProvider.getAll().stream()
                    .filter(b -> b.getPlayerId() == playerId)
                    .count();
            long workersCount = workerProvider.getAll().stream()
                    .filter(w -> w.getPlayerId() == playerId)
                    .count();
            String itemsStr = findInventoryByPlayer(playerId)
                    .map(inv -> inv.getItems().entrySet().stream()
                            .map(e -> e.getKey() + "=" + e.getValue())
                            .collect(Collectors.joining(", ")))
                    .orElse("empty");

            String report = String.format(
                    "Player[%d] %s | money=%.2f | buildings=%d | workers=%d | resources={%s}",
                    player.getId(), player.getName(), player.getMoney(), buildingsCount, workersCount, itemsStr);
            log.info("viewPlayerAssets[3]: {}", report);
            return report;
        } catch (Exception ex) {
            log.error("viewPlayerAssets[ERROR]: {}", ex.getMessage(), ex);
            return "";
        }
    }

    @Override
    public Optional<ResourcePool> viewWorldResources(long sessionId) {
        log.debug("viewWorldResources[1]: sessionId={}", sessionId);
        try {
            if (sessionId <= 0) {
                return Optional.empty();
            }
            Optional<ResourcePool> pool = findPoolBySession(sessionId);
            log.info("viewWorldResources[2]: session={}, found={}", sessionId, pool.isPresent());
            return pool;
        } catch (Exception ex) {
            log.error("viewWorldResources[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public String viewDevelopmentStats(long sessionId) {
        log.debug("viewDevelopmentStats[1]: sessionId={}", sessionId);
        try {
            if (sessionProvider.getRecordById(sessionId).isEmpty()) {
                log.error("viewDevelopmentStats[2]: Session {} not found", sessionId);
                return "";
            }
            List<Player> players = playerProvider.getAll().stream()
                    .filter(p -> p.getSessionId() == sessionId)
                    .collect(Collectors.toList());
            List<Long> playerIds = players.stream().map(Player::getId).collect(Collectors.toList());

            double avgMoney = players.stream().mapToDouble(Player::getMoney).average().orElse(0.0);
            int totalBuildingLevels = buildingProvider.getAll().stream()
                    .filter(b -> playerIds.contains(b.getPlayerId()))
                    .mapToInt(Building::getLevel)
                    .sum();
            long totalWorkers = workerProvider.getAll().stream()
                    .filter(w -> playerIds.contains(w.getPlayerId()))
                    .count();

            String stats = String.format(
                    "Session[%d] DevelopmentStats | players=%d | avgMoney=%.2f | totalBuildingLevels=%d | totalWorkers=%d",
                    sessionId, players.size(), avgMoney, totalBuildingLevels, totalWorkers);
            log.info("viewDevelopmentStats[3]: {}", stats);
            return stats;
        } catch (Exception ex) {
            log.error("viewDevelopmentStats[ERROR]: {}", ex.getMessage(), ex);
            return "";
        }
    }

    @Override
    public String viewResourceConsumptionStats(long sessionId) {
        log.debug("viewResourceConsumptionStats[1]: sessionId={}", sessionId);
        try {
            Optional<ResourcePool> poolOpt = findPoolBySession(sessionId);
            if (poolOpt.isEmpty()) {
                log.error("viewResourceConsumptionStats[2]: ResourcePool not found for session {}", sessionId);
                return "";
            }
            int poolTotal = poolOpt.get().getRemainingResources().values().stream()
                    .mapToInt(Integer::intValue)
                    .sum();

            List<Long> playerIds = playerProvider.getAll().stream()
                    .filter(p -> p.getSessionId() == sessionId)
                    .map(Player::getId)
                    .collect(Collectors.toList());

            int playersTotal = inventoryProvider.getAll().stream()
                    .filter(inv -> playerIds.contains(inv.getPlayerId()))
                    .flatMap(inv -> inv.getItems().values().stream())
                    .mapToInt(Integer::intValue)
                    .sum();

            long recipesCount = recipeProvider.getAll().stream()
                    .filter(r -> r.getSessionId() == sessionId)
                    .count();

            String stats = String.format(
                    "Session[%d] ResourceStats | worldRemaining=%d | heldByPlayers=%d | activeRecipes=%d",
                    sessionId, poolTotal, playersTotal, recipesCount);
            log.info("viewResourceConsumptionStats[3]: {}", stats);
            return stats;
        } catch (Exception ex) {
            log.error("viewResourceConsumptionStats[ERROR]: {}", ex.getMessage(), ex);
            return "";
        }
    }

    @Override
    public void close() {
        if (ownFactory && factory != null) {
            factory.close();
        }
    }
}