package com.kilojust.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One shelf offer: shelf price of one package, package size, and an optional "take N, pay M" promotion.
 */
public final class Offer {
    public final BigDecimal price;
    public final BigDecimal size;
    public final Unit unit;
    public final int take;
    public final int pay;

    public Offer(BigDecimal price, BigDecimal size, Unit unit, int take, int pay) {
        if (price == null || size == null || unit == null || price.signum() <= 0 || size.signum() <= 0
                || take < 1 || take > 99 || pay < 1 || pay > take) {
            throw new IllegalArgumentException("invalid offer");
        }
        this.price = price;
        this.size = size;
        this.unit = unit;
        this.take = take;
        this.pay = pay;
    }

    /** What leaves your pocket to get the promotion. */
    public BigDecimal checkout() {
        return price.multiply(BigDecimal.valueOf(pay));
    }

    /** Price of the reference size (1 kg, 1 L, 1 m or 1 unit), with the promotion applied. */
    public BigDecimal unitPrice() {
        BigDecimal amount = size.multiply(unit.base).multiply(BigDecimal.valueOf(take));
        return checkout().multiply(unit.kind.reference).divide(amount, 6, RoundingMode.HALF_UP);
    }
}
