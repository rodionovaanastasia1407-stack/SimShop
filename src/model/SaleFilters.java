package model;

import java.util.Locale;

public final class SaleFilters {
    private SaleFilters() {}

    public static SaleCondition byTariff(String tariff) {
        return sale -> tariff == null || tariff.isEmpty() || tariff.equals("Все")
                || sale.tariff().equals(tariff);
    }

    public static SaleCondition byName(String query) {
        String text = query == null ? "" : query.toLowerCase(Locale.ROOT);
        return sale -> sale.fullName().toLowerCase(Locale.ROOT).contains(text);
    }
}
