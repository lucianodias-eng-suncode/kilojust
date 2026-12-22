package com.kilojust.core;

import java.math.BigDecimal;

/** Package units. Each converts to a base unit so that offers can be compared. */
public enum Unit {
    G("g", Kind.MASS, "1"), KG("kg", Kind.MASS, "1000"), OZ("oz", Kind.MASS, "28.349523125"), LB("lb", Kind.MASS, "453.59237"),
    ML("ml", Kind.VOLUME, "1"), L("L", Kind.VOLUME, "1000"),
    CM("cm", Kind.LENGTH, "1"), M("m", Kind.LENGTH, "100"),
    EACH("unit", Kind.COUNT, "1");

    /** What can be compared with what, and the reference size shown to the shopper. */
    public enum Kind {
        MASS("kg", "1000"), VOLUME("L", "1000"), LENGTH("m", "100"), COUNT("unit", "1");

        public final String label;
        public final BigDecimal reference;

        Kind(String label, String reference) {
            this.label = label;
            this.reference = new BigDecimal(reference);
        }
    }

    public final String label;
    public final Kind kind;
    public final BigDecimal base;

    Unit(String label, Kind kind, String base) {
        this.label = label;
        this.kind = kind;
        this.base = new BigDecimal(base);
    }

    public static Unit of(String label) {
        for (Unit unit : values()) {
            if (unit.label.equals(label)) {
                return unit;
            }
        }
        return null;
    }
}
