package coffeeshop.service;

<<<<<<< Updated upstream
//Validate input throws ValidationException
final class InputChecks {
    private InputChecks() {}
    //checks also whether it is null
    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
    //checks required input fields
    static void requireFilled(String message, String... values) {
        for (String value : values) {
            if (isBlank(value)) {
                throw new ValidationException(message);
            }
        }
    }
    //checks required boxes
    static void requireChosen(String message, Object... values) {
        for (Object value : values) {
            if (value == null) {
                throw new ValidationException(message);
            }
        }
    }
=======
public class InputChecks {
>>>>>>> Stashed changes
}
