package model;

public enum Tariff {
    START("Старт", 300),
    OPTIMUM("Оптимум", 500),
    UNLIMITED("Безлим", 900),
    PREMIUM("Премиум", 1500);

    private final String title;
    private final int price;

    Tariff(String title, int price) {
        this.title = title;
        this.price = price;
    }

    public String title() { return title; }
    public int price() { return price; }

    public static Tariff find(String title) {
        for (Tariff tariff : values()) {
            if (tariff.title.equals(title)) {
                return tariff;
            }
        }
        return null;
    }
}
