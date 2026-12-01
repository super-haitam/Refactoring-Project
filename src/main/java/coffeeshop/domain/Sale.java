package coffeeshop.domain;

import java.time.LocalDate;
import java.util.Objects;

//Created when an order is paid
public final class Sale {
    private final LocalDate date;
    private final String orderNo;
    private final int amount;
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