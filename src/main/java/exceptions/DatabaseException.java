package exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Custom unchecked exception that extends {@link RuntimeException} and carries an HTTP status code and the error message.
 * The exception is logged at error level when it is created.
 * Intended use is for database related exceptions
 */
public class DatabaseException extends RuntimeException {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseException.class);

    /**
     * How a database exception should look.
     * @param msg the message
     * @param cause the cause from the caught exception
     */
    public DatabaseException( String msg, Throwable cause ){
        super(msg, cause);
        logger.error("DatabaseException: {}", msg, cause);
    }

    public DatabaseException( String msg){
        super(msg);
        logger.error("DatabaseException: {}", msg);
    }
}
