package exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * An exception class made for a more general exception purpose
 */
public class HoneyPotException extends RuntimeException {
    private static final Logger logger = LoggerFactory.getLogger(HoneyPotException.class);

    public HoneyPotException(String message, Throwable cause) {
        super(message, cause);
        logger.error("Honeypot-fejl: {}", message, cause);
    }


}
