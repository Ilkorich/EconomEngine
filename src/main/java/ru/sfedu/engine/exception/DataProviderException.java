package ru.sfedu.engine.exception;

/**
 * Исключение, возникающее при ошибках работы с источниками данных (CSV, XML, JDBC).
 */
public class DataProviderException extends RuntimeException {

    public DataProviderException(String message) {
        super(message);
    }

    public DataProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
