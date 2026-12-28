package ru.sfedu.engine.api.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import ru.sfedu.engine.api.Identifiable;

/**
 * Контракт отображения сущности предметной области на таблицы реляционной БД через JDBC.
 *
 * @param <T> тип сущности
 */
public interface JdbcEntityMapper<T extends Identifiable> {

    void save(Connection conn, T record) throws SQLException;

    boolean delete(Connection conn, long id) throws SQLException;

    Optional<T> findById(Connection conn, long id) throws SQLException;

    List<T> findAll(Connection conn) throws SQLException;
}
