package com.kilojust.core;

import java.util.LinkedHashMap;
import java.util.Map;

/** Interface strings. en is the source language; every key exists in all languages. */
public final class Messages {
    public static final String[] LANGUAGES = {"en", "pt", "fr"};
    public static final Map<String, String[]> ALL = new LinkedHashMap<>();

    static {
        put("tagline", "Which one is really cheaper?", "Qual é mais barato de verdade?", "Lequel est vraiment moins cher ?");
        put("offerA", "Offer A", "Oferta A", "Offre A");
        put("offerB", "Offer B", "Oferta B", "Offre B");
        put("price", "Shelf price", "Preço na gôndola", "Prix en rayon");
        put("size", "Package size", "Tamanho da embalagem", "Contenance");
        put("unit", "Unit", "Unidade", "Unité");
        put("take", "Take", "Leve", "Prenez");
        put("pay", "Pay", "Pague", "Payez");
        put("fill", "Fill in both offers.", "Preencha as duas ofertas.", "Remplissez les deux offres.");
        put("winA", "Offer A is {0}% cheaper.", "A oferta A é {0}% mais barata.", "L’offre A est {0} % moins chère.");
        put("winB", "Offer B is {0}% cheaper.", "A oferta B é {0}% mais barata.", "L’offre B est {0} % moins chère.");
        put("tie", "Same price per unit.", "Mesmo preço por unidade.", "Même prix à l’unité.");
        put("mixed", "These units cannot be compared.", "Essas unidades não se comparam.", "Ces unités ne se comparent pas.");
        put("per", "per", "por", "par");
        put("cart", "Cart", "Carrinho", "Panier");
        put("item", "Item", "Item", "Article");
        put("total", "Amount", "Valor", "Montant");
        put("budget", "Budget", "Orçamento", "Budget");
        put("add", "Add", "Adicionar", "Ajouter");
        put("remove", "Remove", "Remover", "Supprimer");
        put("clear", "Empty cart", "Esvaziar", "Vider le panier");
        put("over", "Over budget.", "Passou do orçamento.", "Budget dépassé.");
        put("invalid", "Check the values.", "Confira os valores.", "Vérifiez les valeurs.");
        put("storage", "This browser is not saving data.", "Este navegador não está salvando.", "Ce navigateur n’enregistre pas.");
        put("currency", "Currency", "Moeda", "Devise");
        put("language", "Language", "Idioma", "Langue");
        put("privacy", "Your data stays on this device. No account.", "Seus dados ficam neste aparelho. Sem conta.",
                "Vos données restent sur cet appareil. Sans compte.");
    }

    private Messages() {
    }

    private static void put(String key, String en, String pt, String fr) {
        ALL.put(key, new String[] {en, pt, fr});
    }

    public static String detect(String browserLanguage) {
        String two = browserLanguage == null || browserLanguage.length() < 2 ? "" : browserLanguage.substring(0, 2);
        return two.equalsIgnoreCase("pt") ? "pt" : two.equalsIgnoreCase("fr") ? "fr" : "en";
    }

    public static String get(String language, String key) {
        String[] row = ALL.get(key);
        if (row == null) {
            return key;
        }
        return row["pt".equals(language) ? 1 : "fr".equals(language) ? 2 : 0];
    }
}
