package exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A more general exception class, made to make it easier for a dev to see where exceptions happends
 */
public class HoneyPotException extends RuntimeException {
    private static final Logger logger = LoggerFactory.getLogger(HoneyPotException.class);

    public HoneyPotException(String message, Throwable cause) {
        super(message, cause);
        logger.error("Honeypot-fejl: {}", message, cause);
    }


}
