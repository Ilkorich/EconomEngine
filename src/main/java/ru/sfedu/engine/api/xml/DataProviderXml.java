package ru.sfedu.engine.api.xml;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.simpleframework.xml.core.Persister;
import ru.sfedu.engine.api.IDataProvider;
import ru.sfedu.engine.api.Identifiable;
import ru.sfedu.engine.exception.DataProviderException;
import ru.sfedu.engine.history.HistoryContent;
import ru.sfedu.engine.history.HistoryStatus;
import ru.sfedu.engine.history.IMongoRepository;
import ru.sfedu.engine.history.JsonUtil;
import ru.sfedu.engine.history.MongoRepository;

/**
 * Универсальный XML-провайдер данных на базе библиотеки SimpleXML с ведением истории изменений в MongoDB.
 *
 * @param <T> тип сущности предметной области
 */
public class DataProviderXml<T extends Identifiable> implements IDataProvider<T> {

    private static final Logger log = LogManager.getLogger(DataProviderXml.class);

    private final Class<T> type;
    private final Path path;
    private List<T> data = new ArrayList<>();
    private final IMongoRepository historyRepository;
    private final boolean ownHistoryRepo;

    public DataProviderXml(Class<T> type, String filePath) {
        this(type, filePath, new MongoRepository(), true);
    }

    public DataProviderXml(Class<T> type, String filePath, IMongoRepository historyRepository) {
        this(type, filePath, historyRepository, false);
    }

    private DataProviderXml(Class<T> type, String filePath, IMongoRepository historyRepository, boolean ownHistoryRepo) {
        if (type == null || filePath == null || filePath.isBlank()) {
            throw new DataProviderException("Entity type and file path must not be null or blank");
        }
        this.type = type;
        this.path = Paths.get(filePath);
        this.historyRepository = historyRepository;
        this.ownHistoryRepo = ownHistoryRepo;
        log.debug("DataProviderXml[0]: created for type={}, path={}", type.getSimpleName(), path);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initDataSource() {
        log.debug("initDataSource[XML][1]: start, path={}", path);
        data = new ArrayList<>();

        try {
            if (Files.exists(path) && Files.isDirectory(path)) {
                throw new DataProviderException("XML path points to a directory: " + path);
            }
            if (Files.notExists(path)) {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                log.info("initDataSource[XML][2]: file not found, empty list initialized");
                return;
            }
            if (Files.size(path) == 0) {
                log.info("initDataSource[XML][3]: file is empty, empty list initialized");
                return;
            }

            Persister persister = new Persister();
            XmlListWrapper<T> wrapper = persister.read(XmlListWrapper.class, path.toFile());
            if (wrapper != null && wrapper.getRecords() != null) {
                data = new ArrayList<>(wrapper.getRecords());
            }
            log.info("initDataSource[XML][4]: loaded records={}", data.size());
        } catch (DataProviderException ex) {
            log.error("initDataSource[XML][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("initDataSource[XML][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("XML init error for path: " + path, ex);
        } finally {
            log.debug("initDataSource[XML][5]: finished, records in memory={}", data.size());
        }
    }

    /**
     * Проверяет существование, корректность XML-структуры и наличие записей в файле.
     *
     * @param filePath путь к XML-файлу
     * @return количество записей в файле
     * @throws DataProviderException если файл отсутствует, повреждён или не содержит записей
     */
    @SuppressWarnings("unchecked")
    public long validateFile(String filePath) {
        log.debug("validateFile[XML][1]: checking path={}", filePath);
        try {
            if (filePath == null || filePath.isBlank()) {
                throw new DataProviderException("File path is null or blank");
            }
            Path checkPath = Paths.get(filePath);
            if (Files.notExists(checkPath) || Files.isDirectory(checkPath)) {
                throw new DataProviderException("XML file not found or is a directory: " + filePath);
            }
            Persister persister = new Persister();
            XmlListWrapper<T> wrapper = persister.read(XmlListWrapper.class, checkPath.toFile());
            if (wrapper == null || wrapper.getRecords() == null || wrapper.getRecords().isEmpty()) {
                throw new DataProviderException("XML file contains no data records: " + filePath);
            }
            long count = wrapper.getRecords().size();
            log.info("validateFile[XML][2]: valid file={}, records={}", filePath, count);
            return count;
        } catch (DataProviderException ex) {
            log.error("validateFile[XML][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("validateFile[XML][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("Error validating XML file: " + filePath, ex);
        } finally {
            log.debug("validateFile[XML][3]: validation completed for {}", filePath);
        }
    }

    @Override
    public void saveRecord(T record) {
        if (record == null || record.getId() <= 0) {
            log.error("saveRecord[XML][ERROR]: invalid record (null or id <= 0)");
            throw new DataProviderException("Record must not be null and must have positive id");
        }
        log.debug("saveRecord[XML][1]: id={}", record.getId());
        HistoryStatus status = HistoryStatus.FAULT;
        try {
            data.removeIf(item -> item.getId() == record.getId());
            data.add(record);
            flush();
            status = HistoryStatus.SUCCESS;
            log.info("saveRecord[XML][2]: saved id={}, total={}", record.getId(), data.size());
        } catch (DataProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("saveRecord[XML][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("XML save error for id=" + record.getId(), ex);
        } finally {
            recordHistory(record, "saveRecordXml", status);
        }
    }

    @Override
    public void deleteRecord(T record) {
        if (record == null || record.getId() <= 0) {
            log.error("deleteRecord[XML][ERROR]: invalid record (null or id <= 0)");
            throw new DataProviderException("Record must not be null and must have positive id");
        }
        log.debug("deleteRecord[XML][1]: id={}", record.getId());
        HistoryStatus status = HistoryStatus.FAULT;
        try {
            boolean removed = data.removeIf(item -> item.getId() == record.getId());
            if (!removed) {
                throw new DataProviderException("Record not found for deletion, id=" + record.getId());
            }
            flush();
            status = HistoryStatus.SUCCESS;
            log.info("deleteRecord[XML][2]: deleted id={}, total={}", record.getId(), data.size());
        } catch (DataProviderException ex) {
            log.error("deleteRecord[XML][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("deleteRecord[XML][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("XML delete error for id=" + record.getId(), ex);
        } finally {
            recordHistory(record, "deleteRecordXml", status);
        }
    }

    @Override
    public Optional<T> getRecordById(long id) {
        log.debug("getRecordById[1]: id={}", id);
        try {
            if (id <= 0) {
                log.error("getRecordById[ERROR]: invalid id={}", id);
                throw new DataProviderException("Id must be positive: " + id);
            }
            Optional<T> result = data.stream()
                    .filter(item -> item.getId() == id)
                    .findFirst();
            log.info("getRecordById[2]: id={}, found={}", id, result.isPresent());
            return result;
        } catch (DataProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("getRecordById[ERROR]: {}", ex.getMessage(), ex);
            return Optional.empty();
        }
    }

    @Override
    public List<T> getAll() {
        try {
            log.debug("getAll: size={}", data.size());
            return new ArrayList<>(data);
        } catch (Exception ex) {
            log.error("getAll[ERROR]: {}", ex.getMessage(), ex);
            return java.util.Collections.emptyList();
        }
    }

    private void flush() {
        log.debug("flush[XML][1]: start, records={}", data.size());
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Persister persister = new Persister();
            persister.write(new XmlListWrapper<>(data), path.toFile());
            log.info("flush[XML][2]: flushed records={}", data.size());
        } catch (Exception ex) {
            log.error("flush[XML][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("XML flush error", ex);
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
            log.error("recordHistory[XML][ERROR]: failed to save history: {}", ex.getMessage());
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