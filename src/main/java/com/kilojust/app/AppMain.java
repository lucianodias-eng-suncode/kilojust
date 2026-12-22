package com.kilojust.app;

import com.kilojust.core.Amounts;
import com.kilojust.core.Cart;
import com.kilojust.core.Compare;
import com.kilojust.core.Messages;
import com.kilojust.core.Offer;
import com.kilojust.core.Unit;
import java.math.BigDecimal;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;
import org.teavm.jso.dom.xml.NodeList;

/** Browser entry point. All user text reaches the page through setTextContent, never as HTML. */
public final class AppMain {
    private static final HTMLDocument DOC = HTMLDocument.current();
    private static String language;
    private static String currency;
    private static Cart cart;
    private static boolean saved = true;
    private static boolean rejected;

    private AppMain() {
    }

    public static void main(String[] args) {
        String stored = load("kilojust.language");
        language = Messages.detect(stored != null ? stored : browserLanguage());
        String money = load("kilojust.currency");
        currency = isCurrency(money) ? money : "pt".equals(language) ? "BRL" : "fr".equals(language) ? "EUR" : "USD";
        cart = Cart.load(load("kilojust.cart"));

        fill("a-unit");
        fill("b-unit");
        setValue("language", language);
        setValue("currency", currency);
        if (cart.budget != null) {
            setValue("budget", cart.budget.toPlainString());
        }

        for (String id : new String[] {"a-price", "a-size", "a-unit", "a-take", "a-pay",
                "b-price", "b-size", "b-unit", "b-take", "b-pay"}) {
            on(id, "input", AppMain::compare);
        }
        on("language", "change", () -> {
            language = Messages.detect(value("language"));
            store("kilojust.language", language);
            render();
        });
        on("currency", "change", () -> {
            if (isCurrency(value("currency"))) {
                currency = value("currency");
                store("kilojust.currency", currency);
                render();
            }
        });
        on("budget", "input", () -> {
            cart.budget = Amounts.parse(value("budget"), 2);
            persist();
            render();
        });
        on("add", "click", () -> {
            rejected = !cart.add(value("item-name"), Amounts.parse(value("item-total"), 2));
            if (!rejected) {
                setValue("item-name", "");
                setValue("item-total", "");
                persist();
            }
            render();
        });
        on("clear", "click", () -> {
            cart.items.clear();
            persist();
            render();
        });
        render();
        DOC.getBody().setAttribute("data-ready", "true");
    }

    private static void render() {
        DOC.getDocumentElement().setAttribute("lang", language);
        NodeList<? extends HTMLElement> labels = DOC.querySelectorAll("[data-t]");
        for (int i = 0; i < labels.getLength(); i++) {
            HTMLElement element = labels.item(i);
            element.setTextContent(Messages.get(language, element.getAttribute("data-t")));
        }
        compare();

        HTMLElement list = element("list");
        list.setTextContent("");
        for (int i = 0; i < cart.items.size(); i++) {
            Cart.Item item = cart.items.get(i);
            HTMLElement row = DOC.createElement("li");
            HTMLElement text = DOC.createElement("span");
            text.setTextContent(item.name + " · " + Amounts.money(item.total, currency));
            HTMLElement button = DOC.createElement("button");
            button.setAttribute("type", "button");
            button.setAttribute("aria-label", Messages.get(language, "remove") + " " + item.name);
            button.setTextContent(Messages.get(language, "remove"));
            final int index = i;
            button.addEventListener("click", event -> {
                cart.items.remove(index);
                persist();
                render();
            });
            row.appendChild(text);
            row.appendChild(button);
            list.appendChild(row);
        }
        element("sum").setTextContent(Amounts.money(cart.total(), currency));
        show("over", cart.overBudget(BigDecimal.ZERO));
        show("invalid", rejected);
        show("storage", !saved);
    }

    private static void compare() {
        Offer a = offer("a");
        Offer b = offer("b");
        element("a-result").setTextContent(describe(a));
        element("b-result").setTextContent(describe(b));
        if (a == null || b == null) {
            element("verdict").setTextContent(Messages.get(language, "fill"));
            return;
        }
        Compare result = Compare.of(a, b);
        String key = result.winner == Compare.Winner.A ? "winA"
                : result.winner == Compare.Winner.B ? "winB"
                : result.winner == Compare.Winner.TIE ? "tie" : "mixed";
        element("verdict").setTextContent(
                Messages.get(language, key).replace("{0}", String.valueOf(result.percent)));
    }

    private static String describe(Offer offer) {
        if (offer == null) {
            return "";
        }
        return Amounts.money(offer.unitPrice(), currency) + " " + Messages.get(language, "per") + " " + offer.unit.kind.label;
    }

    private static Offer offer(String side) {
        BigDecimal price = Amounts.parse(value(side + "-price"), 2);
        BigDecimal size = Amounts.parse(value(side + "-size"), 3);
        Unit unit = Unit.of(value(side + "-unit"));
        int take = count(value(side + "-take"));
        int pay = count(value(side + "-pay"));
        if (price == null || size == null || unit == null || take < 1 || pay < 1 || pay > take) {
            return null;
        }
        return new Offer(price, size, unit, take, pay);
    }

    /** Whole number from 1 to 99, or 0 when the field holds anything else. */
    private static int count(String text) {
        String digits = text.trim();
        if (digits.isEmpty() || digits.length() > 2) {
            return 0;
        }
        for (int i = 0; i < digits.length(); i++) {
            if (digits.charAt(i) < '0' || digits.charAt(i) > '9') {
                return 0;
            }
        }
        return Integer.parseInt(digits);
    }

    private static void persist() {
        saved = store("kilojust.cart", cart.save());
    }

    private static boolean isCurrency(String code) {
        return "USD".equals(code) || "BRL".equals(code) || "EUR".equals(code);
    }

    private static void fill(String id) {
        for (Unit unit : Unit.values()) {
            HTMLElement option = DOC.createElement("option");
            option.setAttribute("value", unit.label);
            option.setTextContent(unit.label);
            element(id).appendChild(option);
        }
    }

    private static void on(String id, String type, Runnable action) {
        element(id).addEventListener(type, event -> action.run());
    }

    private static HTMLElement element(String id) {
        return DOC.getElementById(id);
    }

    private static void show(String id, boolean visible) {
        if (visible) {
            element(id).removeAttribute("hidden");
        } else {
            element(id).setAttribute("hidden", "hidden");
        }
    }

    private static String value(String id) {
        return ((HTMLInputElement) element(id)).getValue();
    }

    private static void setValue(String id, String value) {
        ((HTMLInputElement) element(id)).setValue(value);
    }

    @JSBody(params = "key", script = "try { return localStorage.getItem(key); } catch (e) { return null; }")
    private static native String load(String key);

    @JSBody(params = {"key", "value"}, script = "try { localStorage.setItem(key, value); return true; } catch (e) { return false; }")
    private static native boolean store(String key, String value);

    @JSBody(script = "return navigator.language || 'en';")
    private static native String browserLanguage();
}
