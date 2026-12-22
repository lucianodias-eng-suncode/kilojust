package com.kilojust.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Which of two offers is cheaper per unit, and by how much. */
public final class Compare {
    public enum Winner { A, B, TIE, NOT_COMPARABLE }

    public final Winner winner;
    /** How much less the winner costs per unit, as a whole percentage of the loser. */
    public final int percent;

    private Compare(Winner winner, int percent) {
        this.winner = winner;
        this.percent = percent;
    }

    public static Compare of(Offer a, Offer b) {
        if (a.unit.kind != b.unit.kind) {
            return new Compare(Winner.NOT_COMPARABLE, 0);
        }
        BigDecimal first = a.unitPrice();
        BigDecimal second = b.unitPrice();
        int order = first.compareTo(second);
        if (order == 0) {
            return new Compare(Winner.TIE, 0);
        }
        BigDecimal cheap = first.min(second);
        BigDecimal dear = first.max(second);
        int percent = dear.subtract(cheap).multiply(BigDecimal.valueOf(100))
                .divide(dear, 0, RoundingMode.HALF_UP).intValue();
        return new Compare(order < 0 ? Winner.A : Winner.B, percent);
    }
}
