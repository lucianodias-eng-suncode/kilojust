package com.kilojust.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Parsing and formatting without locale data, which TeaVM does not need to ship. */
public final class Amounts {
    public static final BigDecimal MAX = new BigDecimal("1000000");

    private Amounts() {
    }

    /** Accepts "3", "3.5" or "3,50". Returns null for anything else, including grouping separators. */
    public static BigDecimal parse(String raw, int decimals) {
        String text = raw == null ? "" : raw.trim().replace(',', '.');
        if (text.isEmpty() || text.length() > 12) {
            return null;
        }
        int dot = -1;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '.' && dot < 0) {
                dot = i;
            } else if (c < '0' || c > '9') {
                return null;
            }
        }
        if (dot == 0 || (dot >= 0 && (text.length() - dot - 1 == 0 || text.length() - dot - 1 > decimals))) {
            return null;
        }
        BigDecimal value = new BigDecimal(text);
        return value.signum() > 0 && value.compareTo(MAX) <= 0 ? value : null;
    }

    public static String money(BigDecimal amount, String currency) {
        String group = "BRL".equals(currency) ? "." : "EUR".equals(currency) ? "\u202f" : ",";
        String point = "USD".equals(currency) ? "." : ",";
        String plain = amount.abs().setScale(2, RoundingMode.HALF_UP).toPlainString();
        int dot = plain.indexOf('.');
        StringBuilder out = new StringBuilder(plain.substring(0, dot));
        for (int i = out.length() - 3; i > 0; i -= 3) {
            out.insert(i, group);
        }
        out.append(point).append(plain.substring(dot + 1));
        String sign = amount.signum() < 0 ? "-" : "";
        if ("EUR".equals(currency)) {
            return sign + out + "\u00a0€";
        }
        return sign + ("BRL".equals(currency) ? "R$ " : "$") + out;
    }
}
