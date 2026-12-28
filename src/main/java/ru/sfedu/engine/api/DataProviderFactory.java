package ru.sfedu.engine.api;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.engine.Constants;
import ru.sfedu.engine.api.csv.DataProviderCsv;
import ru.sfedu.engine.api.jdbc.DataProviderJdbc;
import ru.sfedu.engine.api.xml.DataProviderXml;
import ru.sfedu.engine.exception.DataProviderException;
import ru.sfedu.engine.history.IMongoRepository;
import ru.sfedu.engine.history.MongoRepository;
import ru.sfedu.engine.util.PathUtil;

/**
 * Фабрика для создания CRUD-провайдеров данных выбранного типа (CSV, XML, PostgreSQL, MySQL).
 */
public class DataProviderFactory implements AutoCloseable {

    private static final Logger log = LogManager.getLogger(DataProviderFactory.class);

    public static final String TYPE_CSV = "csv";
    public static final String TYPE_XML = "xml";
    public static final String TYPE_JDBC = "jdbc";

    private final String providerType;
    private final Path baseDir;
    private final IMongoRepository historyRepository;
    private final boolean ownHistoryRepo;

    public DataProviderFactory(String providerType) {
        this(providerType, null, new MongoRepository(), true);
    }

    public DataProviderFactory(String providerType, Path baseDir, IMongoRepository historyRepository) {
        this(providerType, baseDir, historyRepository, false);
    }

    private DataProviderFactory(
            String providerType,
            Path baseDir,
            IMongoRepository historyRepository,
            boolean ownHistoryRepo) {
        if (providerType == null || providerType.isBlank()) {
            throw new DataProviderException("Provider type must not be null or blank");
        }
        this.providerType = providerType.trim().toLowerCase();
        this.baseDir = baseDir;
        this.historyRepository = historyRepository;
        this.ownHistoryRepo = ownHistoryRepo;
        log.debug("DataProviderFactory[0]: Initialized for providerType={}", this.providerType);
    }

    public String getProviderType() {
        return providerType;
    }

    /**
     * Создаёт и инициализирует провайдер для указанной сущности.
     *
     * @param type класс сущности предметной области
     * @param <T> тип сущности
     * @return инициализированный IDataProvider
     */
    public <T extends Identifiable> IDataProvider<T> createProvider(Class<T> type) {
        try {
            if (type == null) {
                throw new DataProviderException("Entity type must not be null");
            }
        IDataProvider<T> provider;
        String fileBaseName = type.getSimpleName().toLowerCase() + "s";

        switch (providerType) {
            case TYPE_CSV: {
                Path dir = baseDir != null
                        ? baseDir
                        : Paths.get(PathUtil.resolvePath(Constants.CSV_DATA_DIR, Constants.DEFAULT_CSV_DATA_DIR));
                Path filePath = dir.resolve(fileBaseName + ".csv");
                provider = new DataProviderCsv<>(type, filePath.toString(), historyRepository);
                break;
            }
            case TYPE_XML: {
                Path dir = baseDir != null
                        ? baseDir
                        : Paths.get(PathUtil.resolvePath(Constants.XML_DATA_DIR, Constants.DEFAULT_XML_DATA_DIR));
                Path filePath = dir.resolve(fileBaseName + ".xml");
                provider = new DataProviderXml<>(type, filePath.toString(), historyRepository);
                break;
            }
            case TYPE_JDBC: {
                provider = new DataProviderJdbc<>(type, historyRepository);
                break;
            }
            case Constants.PLATFORM_POSTGRESQL:
            case Constants.PLATFORM_MYSQL: {
                provider = new DataProviderJdbc<>(type, providerType, historyRepository);
                break;
            }
            default:
                log.error("DataProviderFactory[ERROR]: Unsupported provider type: {}", providerType);
                throw new DataProviderException("Unsupported provider type: " + providerType);
        }

        provider.initDataSource();
        return provider;
        } catch (DataProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("DataProviderFactory[ERROR]: {}", ex.getMessage(), ex);
            throw new DataProviderException("Failed to create provider for " + providerType, ex);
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
