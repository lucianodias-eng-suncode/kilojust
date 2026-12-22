package com.kilojust.core;

import java.math.BigDecimal;

/** Plain Java checks, so that the tests need nothing but a JDK. */
public final class CoreTest {
    private static int total;
    private static int failures;

    private static void check(boolean ok, String what) {
        total++;
        if (!ok) {
            failures++;
            System.out.println("FAIL " + what);
        }
    }

    private static BigDecimal n(String text) {
        return new BigDecimal(text);
    }

    private static boolean rejected(String price, String size, int take, int pay) {
        try {
            new Offer(n(price), n(size), Unit.G, take, pay);
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    public static void main(String[] args) {
        Offer big = new Offer(n("9.00"), n("1"), Unit.KG, 1, 1);
        Offer small = new Offer(n("5.00"), n("450"), Unit.G, 1, 1);
        check(big.unitPrice().compareTo(n("9")) == 0, "price per kg");
        check(Compare.of(big, small).winner == Compare.Winner.A && Compare.of(big, small).percent == 19, "bigger is cheaper");
        Offer promo = new Offer(n("5.00"), n("450"), Unit.G, 3, 2);
        check(promo.checkout().compareTo(n("10")) == 0, "take 3 pay 2 checkout");
        check(Compare.of(big, promo).winner == Compare.Winner.B, "promotion wins");
        check(Compare.of(big, new Offer(n("4.5"), n("500"), Unit.G, 1, 1)).winner == Compare.Winner.TIE, "tie");
        check(Compare.of(big, new Offer(n("1"), n("1"), Unit.L, 1, 1)).winner == Compare.Winner.NOT_COMPARABLE, "mixed kinds");
        check(new Offer(n("1"), n("16"), Unit.OZ, 1, 1).unitPrice()
                .compareTo(new Offer(n("1"), n("1"), Unit.LB, 1, 1).unitPrice()) == 0, "16 oz is 1 lb");
        check(new Offer(n("2"), n("50"), Unit.CM, 1, 1).unitPrice().compareTo(n("4")) == 0, "price per metre");
        check(rejected("0", "1", 1, 1) && rejected("1", "0", 1, 1) && rejected("1", "1", 1, 2)
                && rejected("1", "1", 0, 0) && rejected("1", "1", 100, 1), "bad offers rejected");

        for (String good : new String[] {"1", "3,50", " 0.01 ", "1000000"}) {
            check(Amounts.parse(good, 2) != null, "accepted " + good);
        }
        for (String bad : new String[] {null, "", "0", "-1", ".5", "5.", "1.234", "1,234.5", "1e3", "１", "1000000.01", "9999999999999"}) {
            check(Amounts.parse(bad, 2) == null, "rejected " + bad);
        }
        check(Amounts.money(n("1234.5"), "USD").equals("$1,234.50"), "usd");
        check(Amounts.money(n("1234567.895"), "BRL").equals("R$ 1.234.567,90"), "brl");
        check(Amounts.money(n("13.5"), "EUR").equals("13,50\u00a0€"), "eur");

        Cart cart = new Cart();
        check(cart.add("Rice", n("0.10")) && cart.add("Beans", n("0.20")) && cart.total().compareTo(n("0.30")) == 0, "exact sum");
        check(!cart.add("", n("1")) && !cart.add("a\tb", n("1")) && !cart.add("a\nbudget", n("1"))
                && !cart.add("x".repeat(61), n("1")) && !cart.add("x", null), "bad items rejected");
        cart.budget = n("1");
        check(cart.overBudget(n("0.80")) && !cart.overBudget(n("0.70")), "budget");
        Cart back = Cart.load(cart.save());
        check(back.save().equals(cart.save()), "round trip");
        Cart damaged = Cart.load("budget\tabc\ngarbage\n-5\tx\n5\t\n2\tok");
        check(damaged.budget == null && damaged.items.size() == 1, "damaged lines dropped");
        check(Cart.load(null).items.isEmpty() && Cart.load("x".repeat(300_000)).items.isEmpty(), "bad storage");

        boolean all = true;
        for (String[] row : Messages.ALL.values()) {
            for (String value : row) {
                all &= value != null && !value.isEmpty();
            }
        }
        check(all, "every string translated");
        check(Messages.detect("pt-BR").equals("pt") && Messages.detect("FR").equals("fr") && Messages.detect("de").equals("en")
                && Messages.detect(null).equals("en"), "language detection");

        System.out.println((total - failures) + "/" + total + " checks passed");
        System.exit(failures == 0 ? 0 : 1);
    }
}
