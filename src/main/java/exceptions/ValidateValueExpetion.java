package exceptions;

public class ValidateValueExpetion extends RuntimeException {
    public ValidateValueExpetion(String message) {
        super(message);
    }

    public static void validateValue(String input, String msg){
        if(input == null || input.isBlank()){
            throw new ValidateValueExpetion(msg);
        }
    }

}
