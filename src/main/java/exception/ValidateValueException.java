package exception;

/**
 * Custom unchecked exception that extends {@link RuntimeException} and carries the error message and the throwable cause.
 * The exception is logged at error level when it is created.
 * Intended use for validating values
 */
public class ValidateValueException extends RuntimeException {
    public ValidateValueException(String message) {
        super(message);
    }

    /**
     * Checks if the input is null or isblank
     * @param input the value that is going to get checked
     * @param msg the error msg if input is null or blank
     * @throws ValidateValueException if value is null or empty
     */
    public static void validateValue(String input, String msg){
        if(input == null || input.isBlank()){
            throw new ValidateValueException(msg);
        }
    }

}
