package ru.sfedu.engine.api;

import java.util.Optional;
import ru.sfedu.engine.model.*;

/**
 * Внешний API бизнес-логики проекта «Экономический движок»,
 * соответствующий диаграмме вариантов использования.
 */
public interface IEngineApi extends AutoCloseable {

    /**
     * Добыча ресурсов из мирового пула сессии в инвентарь игрока.
     *
     * @param sessionId идентификатор игровой сессии
     * @param playerId идентификатор игрока
     * @param resourceType тип добываемого ресурса
     * @param amount количество добываемого ресурса
     * @return Optional с обновлённым инвентарём игрока
     */
    Optional<Inventory> mineResources(long sessionId, long playerId, ResourceType resourceType, int amount);

    /**
     * Переработка ресурсов игрока согласно заданному рецепту.
     *
     * @param sessionId идентификатор игровой сессии
     * @param playerId идентификатор игрока
     * @param recipeId идентификатор рецепта переработки
     * @return Optional с обновлённым инвентарём игрока
     */
    Optional<Inventory> processResources(long sessionId, long playerId, long recipeId);

    /**
     * Покупка ресурсов игроком на рынке с автоматическим обновлением рыночной цены.
     *
     * @param sessionId идентификатор игровой сессии
     * @param playerId идентификатор игрока
     * @param resourceType тип покупаемого ресурса
     * @param amount количество ресурса
     * @return Optional с обновлённым профилем игрока
     */
    Optional<Player> buyResources(long sessionId, long playerId, ResourceType resourceType, int amount);

    /**
     * Продажа ресурсов игрока на рынке с автоматическим обновлением рыночной цены.
     *
     * @param sessionId идентификатор игровой сессии
     * @param playerId идентификатор игрока
     * @param resourceType тип продаваемого ресурса
     * @param amount количество ресурса
     * @return Optional с обновлённым профилем игрока
     */
    Optional<Player> sellResources(long sessionId, long playerId, ResourceType resourceType, int amount);

    /**
     * Обновление рыночной цены ресурса после торговой операции.
     *
     * @param sessionId идентификатор игровой сессии
     * @param resourceType тип ресурса
     * @param deltaAmount объём сделки
     * @param isPurchase true при покупке (цена растёт), false при продаже (цена снижается)
     * @return Optional с обновлённым рынком
     */
    Optional<Market> updateMarketPrices(long sessionId, ResourceType resourceType, int deltaAmount, boolean isPurchase);

    /**
     * Отправка торгового предложения между игроками.
     *
     * @param offerId идентификатор предложения
     * @param senderPlayerId идентификатор отправителя
     * @param receiverPlayerId идентификатор получателя
     * @param offeredType предлагаемый ресурс
     * @param offeredQty количество предлагаемого ресурса
     * @param requestedType запрашиваемый ресурс
     * @param requestedQty количество запрашиваемого ресурса
     * @return Optional с созданным торговым предложением
     */
    Optional<TradeOffer> sendTradeOffer(
            long offerId,
            long senderPlayerId,
            long receiverPlayerId,
            ResourceType offeredType,
            int offeredQty,
            ResourceType requestedType,
            int requestedQty);

    /**
     * Принятие торгового предложения с обменом ресурсами между инвентарями игроков.
     *
     * @param offerId идентификатор торгового предложения
     * @return Optional с обновлённым предложением в статусе ACCEPTED
     */
    Optional<TradeOffer> acceptTradeOffer(long offerId);

    /**
     * Отклонение торгового предложения.
     *
     * @param offerId идентификатор торгового предложения
     * @return Optional с обновлённым предложением в статусе DECLINED
     */
    Optional<TradeOffer> declineTradeOffer(long offerId);

    /**
     * Найм нового работника для игрока.
     *
     * @param workerId идентификатор работника
     * @param playerId идентификатор игрока
     * @param role специализация работника
     * @param salary зарплата работника
     * @param productivity производительность работника
     * @return Optional с созданным работником
     */
    Optional<Worker> hireWorker(long workerId, long playerId, WorkerRole role, double salary, double productivity);

    /**
     * Повышение квалификации работника за счёт средств игрока.
     *
     * @param workerId идентификатор работника
     * @param upgradeCost стоимость повышения квалификации
     * @return Optional с обновлённым работником
     */
    Optional<Worker> upgradeWorkerQualification(long workerId, double upgradeCost);

    /**
     * Увольнение работника.
     *
     * @param workerId идентификатор работника
     * @return true, если работник успешно уволен
     */
    boolean fireWorker(long workerId);

    /**
     * Строительство нового здания игроком.
     *
     * @param buildingId идентификатор здания
     * @param playerId идентификатор игрока
     * @param type тип здания
     * @param buildCost стоимость строительства
     * @return Optional с построенным зданием
     */
    Optional<Building> buildStructure(long buildingId, long playerId, BuildingType type, double buildCost);

    /**
     * Улучшение уровня существующего здания.
     *
     * @param buildingId идентификатор здания
     * @param upgradeCost стоимость улучшения
     * @return Optional с улучшенным зданием
     */
    Optional<Building> upgradeBuilding(long buildingId, double upgradeCost);

    /**
     * Снос существующего здания.
     *
     * @param buildingId идентификатор здания
     * @return true, если здание успешно снесено
     */
    boolean demolishBuilding(long buildingId);

    /**
     * Выбор итоговой цели развития для игрока.
     *
     * @param goalId идентификатор цели
     * @param playerId идентификатор игрока
     * @param goalType тип цели
     * @param targetValue целевое числовое значение
     * @param targetEntity название целевой сущности (здания или ресурса)
     * @return Optional с сохранённой целью
     */
    Optional<Goal> selectGoal(long goalId, long playerId, GoalType goalType, double targetValue, String targetEntity);

    /**
     * Завершение (финализация) игровой сессии.
     *
     * @param sessionId идентификатор игровой сессии
     * @return Optional с завершённой сессией
     */
    Optional<GameSession> finishSession(long sessionId);

    /**
     * Просмотр имеющихся ресурсов и активов игрока.
     *
     * @param playerId идентификатор игрока
     * @return текстовый отчёт об активах игрока
     */
    String viewPlayerAssets(long playerId);

    /**
     * Просмотр оставшегося мирового количества ресурсов в сессии.
     *
     * @param sessionId идентификатор игровой сессии
     * @return Optional с мировым пулом ресурсов
     */
    Optional<ResourcePool> viewWorldResources(long sessionId);

    /**
     * Просмотр статистики динамики развития по игровой сессии.
     *
     * @param sessionId идентификатор игровой сессии
     * @return текстовый отчёт о динамике развития
     */
    String viewDevelopmentStats(long sessionId);

    /**
     * Просмотр статистики потребления и распределения ресурсов по игровой сессии.
     *
     * @param sessionId идентификатор игровой сессии
     * @return текстовый отчёт о потреблении ресурсов
     */
    String viewResourceConsumptionStats(long sessionId);

    @Override
    void close();
}