package ru.sfedu.engine.history;

import java.util.List;
import java.util.Optional;

/**
 * Интерфейс репозитория для ведения и поиска истории изменений сущностей в MongoDB.
 */
public interface IMongoRepository extends AutoCloseable {

    /**
     * Сохраняет запись истории изменений в MongoDB.
     *
     * @param history объект истории изменений
     * @throws IllegalArgumentException если объект истории некорректен
     */
    void saveHistory(HistoryContent history);

    /**
     * Находит запись истории по её уникальному идентификатору.
     *
     * @param id идентификатор записи (UUID)
     * @return Optional с найденной записью или пустой Optional
     */
    Optional<HistoryContent> findByHistoryId(String id);

    /**
     * Находит все записи истории для указанного класса сущности.
     *
     * @param className простое имя класса (например, "Player")
     * @return список записей истории
     */
    List<HistoryContent> findByClassName(String className);

    /**
     * Находит все записи истории для указанного имени метода.
     *
     * @param methodName имя метода, инициировавшего изменение
     * @return список записей истории
     */
    List<HistoryContent> findByMethodName(String methodName);

    /**
     * Возвращает все записи истории из коллекции.
     *
     * @return список всех записей истории
     */
    List<HistoryContent> getAllHistory();

    /**
     * Удаляет запись истории по её уникальному идентификатору.
     *
     * @param id идентификатор записи (UUID)
     * @return true, если запись была найдена и удалена
     */
    boolean deleteByHistoryId(String id);

    @Override
    void close();
}