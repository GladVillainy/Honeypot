package exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Custom unchecked exception that extends {@link RuntimeException} and carries the error message and the throwable cause.
 * The exception is logged at error level when it is created.
 * Intended use: exceptions regarding ports
 */
public class PortException extends RuntimeException {
    private static final Logger logger = LoggerFactory.getLogger(ApiException.class);

    public PortException(String message, Throwable cause) {
        super(message, cause);
        logger.error("Port-fejl: {}", message, cause);
    }
}
