package coffeeshop.service;

/**
 * Small input checks shared by the services' validate methods.
 */
final class InputChecks {

    private InputChecks() {
    }

    /** True if the text is null or only spaces. */
    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** Throws a ValidationException with {@code message} if any value is null or blank. */
    static void requireFilled(String message, String... values) {
        for (String value : values) {
            if (isBlank(value)) {
                throw new ValidationException(message);
            }
        }
    }

    /** Throws a ValidationException with {@code message} if any value is null. */
    static void requireChosen(String message, Object... values) {
        for (Object value : values) {
            if (value == null) {
                throw new ValidationException(message);
            }
        }
    }
}