package ru.sfedu.engine.api;

import java.util.List;
import java.util.Optional;
import ru.sfedu.engine.exception.DataProviderException;

/**
 * Универсальный интерфейс CRUD-провайдера для работы с источниками данных.
 *
 * @param <T> тип сущности предметной области
 */
public interface IDataProvider<T extends Identifiable> extends AutoCloseable {

    /**
     * Инициализирует источник данных (создаёт файл/таблицу при отсутствии или загружает данные).
     *
     * @throws DataProviderException при ошибке доступа или повреждении источника данных
     */
    void initDataSource();

    /**
     * Сохраняет новую запись или обновляет существующую по идентификатору.
     *
     * @param record сущность для сохранения
     * @throws DataProviderException если запись некорректна или не удалось сохранить данные
     */
    void saveRecord(T record);

    /**
     * Удаляет запись из источника данных.
     *
     * @param record сущность для удаления
     * @throws DataProviderException если запись некорректна или не найдена
     */
    void deleteRecord(T record);

    /**
     * Возвращает запись по идентификатору.
     *
     * @param id идентификатор записи
     * @return Optional с найденной записью или пустой Optional
     * @throws DataProviderException если передан некорректный идентификатор
     */
    Optional<T> getRecordById(long id);

    /**
     * Возвращает список всех записей из источника данных.
     *
     * @return список всех записей
     */
    List<T> getAll();

    @Override
    default void close() {
    }
}
