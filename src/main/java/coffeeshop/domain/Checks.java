package coffeeshop.domain;

//Does checks on arguments depending whether they are required or not
final class Checks {
    private Checks() {}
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