package ru.sfedu.engine.api.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.api.IDataProvider;
import ru.sfedu.engine.api.Identifiable;
import ru.sfedu.engine.exception.DataProviderException;
import ru.sfedu.engine.history.HistoryContent;
import ru.sfedu.engine.history.HistoryStatus;
import ru.sfedu.engine.history.IMongoRepository;
import ru.sfedu.engine.history.JsonUtil;
import ru.sfedu.engine.history.MongoRepository;

/**
 * Универсальный JDBC-провайдер данных с поддержкой PostgreSQL и MySQL,
 * транзакций и журналирования истории изменений в MongoDB.
 *
 * @param <T> тип сущности предметной области
 */
public class DataProviderJdbc<T extends Identifiable> implements IDataProvider<T> {

    private static final Logger log = LogManager.getLogger(DataProviderJdbc.class);

    private final Class<T> type;
    private final JdbcConnectionManager connectionManager;
    private final JdbcEntityMapper<T> mapper;
    private final IMongoRepository historyRepository;
    private final boolean ownHistoryRepo;

    public DataProviderJdbc(Class<T> type) {
        this(type, new JdbcConnectionManager(), new MongoRepository(), true);
    }

    public DataProviderJdbc(Class<T> type, String platform) {
        this(type, new JdbcConnectionManager(platform), new MongoRepository(), true);
    }

    public DataProviderJdbc(Class<T> type, IMongoRepository historyRepository) {
        this(type, new JdbcConnectionManager(), historyRepository, false);
    }

    public DataProviderJdbc(Class<T> type, String platform, IMongoRepository historyRepository) {
        this(type, new JdbcConnectionManager(platform), historyRepository, false);
    }

    private DataProviderJdbc(
            Class<T> type,
            JdbcConnectionManager connectionManager,
            IMongoRepository historyRepository,
            boolean ownHistoryRepo) {
        if (type == null) {
            throw new DataProviderException("Entity type must not be null");
        }
        this.type = type;
        this.connectionManager = connectionManager;
        this.mapper = JdbcMapperRegistry.getMapper(type);
        this.historyRepository = historyRepository;
        this.ownHistoryRepo = ownHistoryRepo;
        log.debug("DataProviderJdbc[0]: Created for type={}, platform={}",
                type.getSimpleName(), connectionManager.getPlatform());
    }

    public String getPlatform() {
        return connectionManager.getPlatform();
    }

    @Override
    public void initDataSource() {
        log.debug("initDataSource[JDBC][1]: type={}, platform={}",
                type.getSimpleName(), getPlatform());
        connectionManager.initSchema();
        log.info("initDataSource[JDBC][2]: ready for {} on {}", type.getSimpleName(), getPlatform());
    }

    @Override
    public void saveRecord(T record) {
        if (record == null || record.getId() <= 0) {
            log.error("saveRecord[JDBC][ERROR]: invalid record (null or id <= 0)");
            throw new DataProviderException("Record must not be null and must have positive id");
        }
        log.debug("saveRecord[JDBC][1]: type={}, id={}, platform={}",
                type.getSimpleName(), record.getId(), getPlatform());
        HistoryStatus status = HistoryStatus.FAULT;
        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                mapper.save(conn, record);
                conn.commit();
                status = HistoryStatus.SUCCESS;
                log.info("saveRecord[JDBC][2]: saved {} id={} on {}",
                        type.getSimpleName(), record.getId(), getPlatform());
            } catch (Exception ex) {
                rollbackQuietly(conn);
                throw ex;
            }
        } catch (DataProviderException ex) {
            log.error("saveRecord[JDBC][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("saveRecord[JDBC][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("JDBC save error on " + getPlatform(), ex);
        } finally {
            recordHistory(record, "saveRecordJdbc", status);
        }
    }

    @Override
    public void deleteRecord(T record) {
        if (record == null || record.getId() <= 0) {
            log.error("deleteRecord[JDBC][ERROR]: invalid record (null or id <= 0)");
            throw new DataProviderException("Record must not be null and must have positive id");
        }
        log.debug("deleteRecord[JDBC][1]: type={}, id={}, platform={}",
                type.getSimpleName(), record.getId(), getPlatform());
        HistoryStatus status = HistoryStatus.FAULT;
        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean deleted = mapper.delete(conn, record.getId());
                if (!deleted) {
                    conn.rollback();
                    throw new DataProviderException("Record not found for deletion, id=" + record.getId());
                }
                conn.commit();
                status = HistoryStatus.SUCCESS;
                log.info("deleteRecord[JDBC][2]: deleted {} id={} on {}",
                        type.getSimpleName(), record.getId(), getPlatform());
            } catch (Exception ex) {
                rollbackQuietly(conn);
                throw ex;
            }
        } catch (DataProviderException ex) {
            log.error("deleteRecord[JDBC][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("deleteRecord[JDBC][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("JDBC delete error on " + getPlatform(), ex);
        } finally {
            recordHistory(record, "deleteRecordJdbc", status);
        }
    }

    @Override
    public Optional<T> getRecordById(long id) {
        if (id <= 0) {
            log.error("getRecordById[JDBC][ERROR]: invalid id={}", id);
            throw new DataProviderException("Id must be positive: " + id);
        }
        log.debug("getRecordById[JDBC][1]: type={}, id={}, platform={}",
                type.getSimpleName(), id, getPlatform());
        try (Connection conn = connectionManager.getConnection()) {
            Optional<T> result = mapper.findById(conn, id);
            log.info("getRecordById[JDBC][2]: type={}, id={}, found={}",
                    type.getSimpleName(), id, result.isPresent());
            return result;
        } catch (Exception ex) {
            log.error("getRecordById[JDBC][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("JDBC select error on " + getPlatform(), ex);
        }
    }

    @Override
    public List<T> getAll() {
        log.debug("getAll[JDBC][1]: type={}, platform={}", type.getSimpleName(), getPlatform());
        try (Connection conn = connectionManager.getConnection()) {
            List<T> result = mapper.findAll(conn);
            log.info("getAll[JDBC][2]: loaded {} {} records from {}",
                    result.size(), type.getSimpleName(), getPlatform());
            return result;
        } catch (Exception ex) {
            log.error("getAll[JDBC][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("JDBC selectAll error on " + getPlatform(), ex);
        }
    }

    private void rollbackQuietly(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.rollback();
            }
        } catch (SQLException ex) {
            log.error("rollbackQuietly[JDBC][ERROR]: {}", ex.getMessage());
        }
    }

    private void recordHistory(T record, String methodName, HistoryStatus status) {
        if (historyRepository == null || record == null) {
            return;
        }
        try {
            HistoryContent history = new HistoryContent(
                    record.getClass().getSimpleName(),
                    methodName,
                    JsonUtil.objectToMap(record),
                    status
            );
            historyRepository.saveHistory(history);
        } catch (Exception ex) {
            log.error("recordHistory[JDBC][ERROR]: failed to save history: {}", ex.getMessage());
        }
    }

    @Override
    public void close() {
        try {
            if (ownHistoryRepo && historyRepository != null) {
                historyRepository.close();
            }
        } catch (Exception ex) {
            log.error("close[ERROR]: {}", ex.getMessage(), ex);
        }
    }
}
