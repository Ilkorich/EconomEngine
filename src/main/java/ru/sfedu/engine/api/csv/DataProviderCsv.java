package ru.sfedu.engine.api.csv;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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
 * CSV-провайдер данных на базе библиотеки OpenCSV с ведением истории изменений в MongoDB.
 *
 * @param <T> тип сущности предметной области
 */
public class DataProviderCsv<T extends Identifiable> implements IDataProvider<T> {

    private static final Logger log = LogManager.getLogger(DataProviderCsv.class);

    private final Class<T> type;
    private final Path path;
    private final List<T> data = new ArrayList<>();
    private final IMongoRepository historyRepository;
    private final boolean ownHistoryRepo;

    public DataProviderCsv(Class<T> type, String filePath) {
        this(type, filePath, new MongoRepository(), true);
    }

    public DataProviderCsv(Class<T> type, String filePath, IMongoRepository historyRepository) {
        this(type, filePath, historyRepository, false);
    }

    private DataProviderCsv(Class<T> type, String filePath, IMongoRepository historyRepository, boolean ownHistoryRepo) {
        if (type == null || filePath == null || filePath.isBlank()) {
            throw new DataProviderException("Entity type and file path must not be null or blank");
        }
        this.type = type;
        this.path = Paths.get(filePath);
        this.historyRepository = historyRepository;
        this.ownHistoryRepo = ownHistoryRepo;
        log.debug("DataProviderCsv[0]: created for type={}, path={}", type.getSimpleName(), path);
    }

    @Override
    public void initDataSource() {
        log.debug("initDataSource[CSV][1]: start, path={}", path);
        data.clear();

        try {
            if (Files.exists(path) && Files.isDirectory(path)) {
                throw new DataProviderException("CSV path points to a directory: " + path);
            }
            if (Files.notExists(path)) {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                Files.createFile(path);
                log.info("initDataSource[CSV][2]: file created: {}", path);
                return;
            }
            if (Files.size(path) == 0) {
                log.info("initDataSource[CSV][3]: file is empty: {}", path);
                return;
            }

            HeaderColumnNameMappingStrategy<T> strategy = new HeaderColumnNameMappingStrategy<>();
            strategy.setType(type);

            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                CsvToBean<T> csvToBean = new CsvToBeanBuilder<T>(reader)
                        .withMappingStrategy(strategy)
                        .withIgnoreLeadingWhiteSpace(true)
                        .build();
                data.addAll(csvToBean.parse());
            }

            log.info("initDataSource[CSV][4]: loaded records={}", data.size());
        } catch (DataProviderException ex) {
            log.error("initDataSource[CSV][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("initDataSource[CSV][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("CSV init error for path: " + path, ex);
        } finally {
            log.debug("initDataSource[CSV][5]: finished, records in memory={}", data.size());
        }
    }

    /**
     * Проверяет существование, доступность для чтения и непустое содержимое CSV-файла.
     *
     * @param filePath путь к проверяемому файлу
     * @return количество строк данных (без заголовка)
     * @throws DataProviderException если файл не найден, является директорией или пуст
     */
    public long validateFile(String filePath) {
        log.debug("validateFile[CSV][1]: checking path={}", filePath);
        try {
            if (filePath == null || filePath.isBlank()) {
                throw new DataProviderException("File path is null or blank");
            }
            Path checkPath = Paths.get(filePath);
            if (Files.notExists(checkPath) || Files.isDirectory(checkPath)) {
                throw new DataProviderException("CSV file not found or is a directory: " + filePath);
            }
            List<String> lines = Files.readAllLines(checkPath, StandardCharsets.UTF_8);
            if (lines.size() <= 1) {
                throw new DataProviderException("CSV file contains no data records: " + filePath);
            }
            long count = lines.stream().skip(1).filter(line -> !line.isBlank()).count();
            log.info("validateFile[CSV][2]: valid file={}, records={}", filePath, count);
            return count;
        } catch (DataProviderException ex) {
            log.error("validateFile[CSV][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("validateFile[CSV][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("Error validating CSV file: " + filePath, ex);
        } finally {
            log.debug("validateFile[CSV][3]: validation completed for {}", filePath);
        }
    }

    @Override
    public void saveRecord(T record) {
        if (record == null || record.getId() <= 0) {
            log.error("saveRecord[CSV][ERROR]: invalid record (null or id <= 0)");
            throw new DataProviderException("Record must not be null and must have positive id");
        }
        log.debug("saveRecord[CSV][1]: id={}", record.getId());
        HistoryStatus status = HistoryStatus.FAULT;
        try {
            data.removeIf(item -> item.getId() == record.getId());
            data.add(record);
            flush();
            status = HistoryStatus.SUCCESS;
            log.info("saveRecord[CSV][2]: saved id={}, total={}", record.getId(), data.size());
        } catch (DataProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("saveRecord[CSV][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("CSV save error for id=" + record.getId(), ex);
        } finally {
            recordHistory(record, "saveRecordCsv", status);
        }
    }

    @Override
    public void deleteRecord(T record) {
        if (record == null || record.getId() <= 0) {
            log.error("deleteRecord[CSV][ERROR]: invalid record (null or id <= 0)");
            throw new DataProviderException("Record must not be null and must have positive id");
        }
        log.debug("deleteRecord[CSV][1]: id={}", record.getId());
        HistoryStatus status = HistoryStatus.FAULT;
        try {
            boolean removed = data.removeIf(item -> item.getId() == record.getId());
            if (!removed) {
                throw new DataProviderException("Record not found for deletion, id=" + record.getId());
            }
            flush();
            status = HistoryStatus.SUCCESS;
            log.info("deleteRecord[CSV][2]: deleted id={}, total={}", record.getId(), data.size());
        } catch (DataProviderException ex) {
            log.error("deleteRecord[CSV][ERROR]: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("deleteRecord[CSV][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("CSV delete error for id=" + record.getId(), ex);
        } finally {
            recordHistory(record, "deleteRecordCsv", status);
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
        log.debug("flush[CSV][1]: start, records={}", data.size());
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            HeaderColumnNameMappingStrategy<T> strategy = new HeaderColumnNameMappingStrategy<>();
            strategy.setType(type);

            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                StatefulBeanToCsv<T> beanToCsv = new StatefulBeanToCsvBuilder<T>(writer)
                        .withMappingStrategy(strategy)
                        .build();
                beanToCsv.write(data);
            }
            log.info("flush[CSV][2]: flushed records={}", data.size());
        } catch (Exception ex) {
            log.error("flush[CSV][ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("CSV flush error", ex);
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
            log.error("recordHistory[CSV][ERROR]: failed to save history: {}", ex.getMessage());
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