package com.kilojust.core;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Shopping cart with an optional budget, stored as plain text lines. */
public final class Cart {
    public static final int MAX_ITEMS = 500;
    public static final int MAX_NAME = 60;

    public static final class Item {
        public final String name;
        public final BigDecimal total;

        public Item(String name, BigDecimal total) {
            this.name = name;
            this.total = total;
        }
    }

    public final List<Item> items = new ArrayList<>();
    public BigDecimal budget;

    /** Returns false when the name or amount is not acceptable or the cart is full. */
    public boolean add(String name, BigDecimal total) {
        String clean = clean(name);
        if (clean == null || total == null || total.signum() <= 0 || total.compareTo(Amounts.MAX) > 0
                || items.size() >= MAX_ITEMS) {
            return false;
        }
        items.add(new Item(clean, total));
        return true;
    }

    public BigDecimal total() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Item item : items) {
            sum = sum.add(item.total);
        }
        return sum;
    }

    public boolean overBudget(BigDecimal next) {
        return budget != null && total().add(next).compareTo(budget) > 0;
    }

    public static String clean(String raw) {
        String name = raw == null ? "" : raw.trim();
        if (name.isEmpty() || name.length() > MAX_NAME) {
            return null;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) {
                return null;
            }
        }
        return name;
    }

    public String save() {
        StringBuilder out = new StringBuilder("budget\t").append(budget == null ? "" : budget.toPlainString());
        for (Item item : items) {
            out.append('\n').append(item.total.toPlainString()).append('\t').append(item.name);
        }
        return out.toString();
    }

    /** Damaged or edited lines are dropped instead of breaking the app. */
    public static Cart load(String text) {
        Cart cart = new Cart();
        if (text == null || text.length() > 200_000) {
            return cart;
        }
        for (String line : text.split("\n")) {
            int tab = line.indexOf('\t');
            if (tab < 0) {
                continue;
            }
            String head = line.substring(0, tab);
            String tail = line.substring(tab + 1);
            if ("budget".equals(head)) {
                cart.budget = Amounts.parse(tail, 2);
            } else {
                cart.add(tail, Amounts.parse(head, 2));
            }
        }
        return cart;
    }
}
