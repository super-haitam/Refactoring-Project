package coffeeshop.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A paid order (table {@code salesinfo}): date, order number and amount.
 * Created when an order is paid; never changed afterwards.
 */
public final class Sale {

    private final LocalDate date;
    private final String orderNo;
    private final int amount;

    /**
     * @param orderNo order number given at Proceed, e.g. "OCF-123"
     * @param amount  the order total
     * @throws IllegalArgumentException if orderNo is blank or amount is negative
     */
    public Sale(LocalDate date, String orderNo, int amount) {
        this.date = Objects.requireNonNull(date, "date");
        this.orderNo = Checks.requireText(orderNo, "Order number");
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative: " + amount);
        }
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Sale other && date.equals(other.date)
                && orderNo.equals(other.orderNo) && amount == other.amount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, orderNo, amount);
    }

    @Override
    public String toString() {
        return "Sale[" + date + ", " + orderNo + ", " + amount + "]";
    }
}