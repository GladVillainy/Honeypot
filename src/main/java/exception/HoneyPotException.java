package exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Custom unchecked exception that extends {@link RuntimeException} and carries the error message and the throwable cause.
 * The exception is logged at error level when it is created.
 * Intended use: general purpose
 */
public class HoneyPotException extends RuntimeException {
    private static final Logger logger = LoggerFactory.getLogger(HoneyPotException.class);

    public HoneyPotException(String message, Throwable cause) {
        super(message, cause);
        logger.error("Honeypot-fejl: {}", message, cause);
    }


}
