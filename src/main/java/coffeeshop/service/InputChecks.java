package coffeeshop.service;

final class InputChecks {

    private InputChecks() {
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    static void requireFilled(String message, String... values) {
        for (String value : values) {
            if (isBlank(value)) {
                throw new ValidationException(message);
            }
        }
    }

    static void requireChosen(String message, Object... values) {
        for (Object value : values) {
            if (value == null) {
                throw new ValidationException(message);
            }
        }
    }
}