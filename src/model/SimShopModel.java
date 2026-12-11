package model;
import java.time.*;
import java.util.*;
public class SimShopModel {
    public static final LocalDate TODAY = LocalDate.of(2026,12,3);
    public static final List<String> TARIFFS = Arrays.stream(Tariff.values())
            .map(Tariff::title).toList();
    private final SimSaleRepository repository;
    private final SaleFormValidator validator = new SaleFormValidator();
    private final List<SaleChangeListener> listeners = new ArrayList<>();

    public void addChangeListener(SaleChangeListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void removeChangeListener(SaleChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyChanged() {
        for (SaleChangeListener listener : List.copyOf(listeners)) {
            listener.salesChanged();
        }
    }

    public SimShopModel() {
        this(new InMemorySimSaleRepository());
        loadSampleData();
    }

    public SimShopModel(SimSaleRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    private void loadSampleData() {
        String data = """
03.12.2026;Анна Смирнова;4512;123456;450-001;+79121234567;Безлим
03.12.2026;Иван Петров;4512;234567;450-002;+79121234568;Старт
03.12.2026;Ольга Иванова;4513;345678;450-003;+79031112233;Оптимум
01.12.2026;Пётр Соколов;4513;456789;450-004;+79031112234;Премиум
28.11.2026;Мария Лебедева;4514;567890;450-005;+79129998877;Безлим
27.11.2026;Дмитрий Ким;4514;678901;450-006;+79035556677;Старт
20.11.2026;Сергей Волков;4515;789012;450-007;+79261112233;Оптимум
15.10.2026;Елена Морозова;4515;890123;450-008;+79261112234;Безлим
05.03.2026;Анна Смирнова;4512;123456;450-001;+79121234569;Премиум
12.12.2025;Иван Петров;4512;234567;450-002;+79121234570;Старт
02.12.2026;Артём Новиков;4516;901234;450-009;+79811112233;Оптимум
03.12.2026;Артём Новиков;4516;901234;450-009;+79811112234;Безлим
""";
        for (String line : data.lines().toList()) {
            String[] p = line.split(";");
            String error = tryAdd(p[1],p[2],p[3],p[4],p[5],p[0],p[6]);
            if (error != null) throw new IllegalStateException(error);
        }
    }
    public int total() { return repository.findAll().size(); }
    public int numberOf(SimSale sale) { return repository.findAll().indexOf(sale)+1; }
    // Сначала проверяем все поля, затем изменяем журнал только при успехе.
    public String tryAdd(String fullName,String series,String number,String code,String phone,String dateText,String tariff) {
        var form = new SaleFormData(fullName, series, number, code, phone, dateText, tariff);
        String error = validator.validate(form);
        if (error != null) return error;
        Tariff selected = Tariff.find(tariff);
        if (repository.findAll().stream().anyMatch(s -> s.phone().equals(phone))) return "Телефон: номер уже оформлен";
        repository.save(new SimSale(LocalDate.parse(dateText,Validators.DATE),fullName,series,number,code,phone,tariff,selected.price()));
        notifyChanged();
        return null;
    }
    public List<SimSale> filtered(String tariff,String nameQuery) {
        SaleCondition tariffCondition = SaleFilters.byTariff(tariff);
        SaleCondition nameCondition = SaleFilters.byName(nameQuery);
        return repository.findAll().stream()
                .filter(tariffCondition::test)
                .filter(nameCondition::test)
                .toList();
    }
    public int countPeriod(List<SimSale> list, String period) {
        return SimSaleAnalytics.countPeriod(list, period);
    }

    public int revenue(List<SimSale> list) {
        return SimSaleAnalytics.revenue(list);
    }

    public String average(List<SimSale> list) {
        return SimSaleAnalytics.average(list);
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        return SimSaleAnalytics.revenueByTariff(list, tariff);
    }

    public List<String> top3(List<SimSale> list) {
        return SimSaleAnalytics.top3(list);
    }

    public int uniqueClients(List<SimSale> list) {
        return SimSaleAnalytics.uniqueClients(list);
    }
}
