package coffeeshop.domain;

/**
 * Argument checks shared by the domain classes.
 */
final class Checks {

    private Checks() {
    }

    /**
     * Returns {@code value} trimmed.
     *
     * @throws IllegalArgumentException if {@code value} is null or blank, naming {@code what}
     */
    static String requireText(String value, String what) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(what + " is required");
        }
        return value.trim();
    }

    /** Returns {@code value} trimmed, or {@code ""} when it is null. For optional text fields. */
    static String optionalText(String value) {
        return value == null ? "" : value.trim();
    }
}