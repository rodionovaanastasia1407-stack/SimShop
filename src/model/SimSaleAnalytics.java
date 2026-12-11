package model;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public final class SimSaleAnalytics {
    private SimSaleAnalytics() {}
    // Периоды привязаны к учебной дате, а не к системным часам.
    public static int countPeriod(List<SimSale> list,String period) {
        if (period == null) return 0;
        return (int) list.stream().filter(s -> switch(period) {
            case "День" -> s.date().equals(SimShopModel.TODAY);
            case "Неделя" -> !s.date().isBefore(SimShopModel.TODAY.minusDays(6)) && !s.date().isAfter(SimShopModel.TODAY);
            case "Месяц" -> YearMonth.from(s.date()).equals(YearMonth.from(SimShopModel.TODAY));
            case "Год" -> s.date().getYear() == SimShopModel.TODAY.getYear();
            default -> false;
        }).count();
    }
    public static int revenue(List<SimSale> list) { return list.stream().mapToInt(SimSale::price).sum(); }
    public static String average(List<SimSale> list) { return list.isEmpty() ? "—" : String.format(Locale.ROOT,"%.2f",(double)revenue(list)/list.size()); }
    public static int revenueByTariff(List<SimSale> list,String tariff) { return list.stream().filter(s -> s.tariff().equals(tariff)).mapToInt(SimSale::price).sum(); }
    // При одинаковом количестве продаж сортируем тарифы по алфавиту.
    public static List<String> top3(List<SimSale> list) {
        return list.stream().collect(Collectors.groupingBy(SimSale::tariff,Collectors.counting())).entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).limit(3).map(e -> e.getKey()+" — "+e.getValue()).toList();
    }
    public static int uniqueClients(List<SimSale> list) { return (int)list.stream().map(s -> s.passportSeries()+":"+s.passportNumber()).distinct().count(); }
}
