package ru.sfedu.engine;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.api.IDataProvider;
import ru.sfedu.engine.api.csv.DataProviderCsv;
import ru.sfedu.engine.api.xml.DataProviderXml;
import ru.sfedu.engine.model.Market;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.ResourceType;
import ru.sfedu.engine.util.PathUtil;

/**
 * Базовые аналитические и вспомогательные операции над коллекциями сущностей.
 */
public class BaseLogic {

    private static final Logger logger = LogManager.getLogger(BaseLogic.class);

    /**
     * Подсчитывает суммарное количество указанного ресурса у всех игроков из списка.
     *
     * @param players список игроков
     * @param type тип ресурса
     * @return суммарное количество ресурса (0 при пустом списке или null)
     */
    public int calculateTotalResourceForAllPlayers(List<Player> players, ResourceType type) {
        logger.debug("calculateTotalResourceForAllPlayers[1]: Started with type={}", type);
        try {
            if (players == null || players.isEmpty() || type == null) {
                logger.warn("calculateTotalResourceForAllPlayers[2]: Empty player list or null resource type");
                return 0;
            }
            int totalAmount = players.stream().filter(Objects::nonNull).map(Player::getInventory)
                    .filter(Objects::nonNull).map(inv -> inv.getItems()).filter(Objects::nonNull)
                    .mapToInt(items -> items.getOrDefault(type, 0)).sum();
            logger.info("calculateTotalResourceForAllPlayers[3]: Total {} = {}", type, totalAmount);
            return totalAmount;
        } catch (Exception ex) {
            logger.error("calculateTotalResourceForAllPlayers[ERROR]: {}", ex.getMessage(), ex);
            return 0;
        }
    }

    /**
     * Находит самый дешёвый ресурс на рынке по текущим ценам.
     *
     * @param market объект рынка с текущими ценами
     * @return Optional с самым дешёвым ресурсом или пустой Optional
     */
    public Optional<ResourceType> getCheapestResourceOnMarket(Market market) {
        logger.debug("getCheapestResourceOnMarket[1]: Analyzing market prices");
        try {
            if (market == null || market.getPrices() == null || market.getPrices().isEmpty()) {
                logger.error("getCheapestResourceOnMarket[2]: Market is null or empty");
                return Optional.empty();
            }
            Optional<ResourceType> cheapest = market.getPrices().entrySet().stream()
                    .filter(e -> e.getKey() != null && e.getValue() != null)
                    .min(Comparator.comparingDouble(Map.Entry::getValue))
                    .map(Map.Entry::getKey);
            logger.info("getCheapestResourceOnMarket[3]: Cheapest resource={}", cheapest.orElse(null));
            return cheapest;
        } catch (Exception ex) {
            logger.error("getCheapestResourceOnMarket[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    /**
     * Создаёт и инициализирует CSV-провайдер для сущности Player.
     *
     * @return инициализированный CSV-провайдер
     */
    public IDataProvider<Player> createPlayerCsvProvider() {
        String path = PathUtil.resolvePath(Constants.PLAYER_CSV_PATH, Constants.DEFAULT_PLAYER_CSV_PATH);
        logger.debug("createPlayerCsvProvider[1]: path={}", path);
        IDataProvider<Player> provider = new DataProviderCsv<>(Player.class, path);
        provider.initDataSource();
        return provider;
    }

    /**
     * Создаёт и инициализирует XML-провайдер для сущности Player.
     *
     * @return инициализированный XML-провайдер
     */
    public IDataProvider<Player> createPlayerXmlProvider() {
        String path = PathUtil.resolvePath(Constants.PLAYER_XML_PATH, Constants.DEFAULT_PLAYER_XML_PATH);
        logger.debug("createPlayerXmlProvider[1]: path={}", path);
        IDataProvider<Player> provider = new DataProviderXml<>(Player.class, path);
        provider.initDataSource();
        return provider;
    }

    public void savePlayerCsv(Player player) {
        try (IDataProvider<Player> provider = createPlayerCsvProvider()) {
            provider.saveRecord(player);
        }
    }

    public Optional<Player> getPlayerCsvById(long id) {
        try (IDataProvider<Player> provider = createPlayerCsvProvider()) {
            return provider.getRecordById(id);
        }
    }

    public void deletePlayerCsv(Player player) {
        try (IDataProvider<Player> provider = createPlayerCsvProvider()) {
            provider.deleteRecord(player);
        }
    }

    public void savePlayerXml(Player player) {
        try (IDataProvider<Player> provider = createPlayerXmlProvider()) {
            provider.saveRecord(player);
        }
    }

    public Optional<Player> getPlayerXmlById(long id) {
        try (IDataProvider<Player> provider = createPlayerXmlProvider()) {
            return provider.getRecordById(id);
        }
    }

    public void deletePlayerXml(Player player) {
        try (IDataProvider<Player> provider = createPlayerXmlProvider()) {
            provider.deleteRecord(player);
        }
    }
}