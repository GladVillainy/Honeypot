package exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * an exception class made for port related incidents
 */
public class PortException extends RuntimeException {
    private static final Logger logger = LoggerFactory.getLogger(ApiException.class);

    public PortException(String message, Throwable cause) {
        super(message, cause);
        logger.error("Honeypot-fejl: {}", message, cause);
    }
}
