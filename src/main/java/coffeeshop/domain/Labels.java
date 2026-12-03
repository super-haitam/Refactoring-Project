package coffeeshop.domain;

import java.util.function.Function;

/**
 * Lookup shared by the enums that are stored in the database as display text
 * ({@link ProductType}, {@link EmployeeCategory}, {@link BloodGroup}, {@link Role}).
 */
// Facilitate extracting enum values from db texts
final class Labels {
    private Labels() {}
    static <E extends Enum<E>> E find(E[] values, Function<E, String> labelOf, String label, String what) {
        if (label == null) {
            throw new IllegalArgumentException("No " + what + " given");
        }
        String wanted = label.trim();
        for (E value : values) {
            if (labelOf.apply(value).equalsIgnoreCase(wanted)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown " + what + ": " + label);
    }
}