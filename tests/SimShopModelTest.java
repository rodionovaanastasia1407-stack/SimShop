import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import model.*;
import java.util.List;

class SimShopModelTest {
    private SimShopModel model;

    @BeforeEach
    void setUp() {
        model = new SimShopModel();
    }

    @Test
    void initialStatistics() {
        var actual = model.filtered("Все", "");
        Assertions.assertEquals(12, actual.size());
        Assertions.assertEquals(9000, model.revenue(actual));
        Assertions.assertEquals("750.00", model.average(actual));
        Assertions.assertEquals(4, model.countPeriod(actual, "День"));
        Assertions.assertEquals(8, model.countPeriod(actual, "Неделя"));
        Assertions.assertEquals(6, model.countPeriod(actual, "Месяц"));
        Assertions.assertEquals(11, model.countPeriod(actual, "Год"));
    }

    @Test
    void filterByTariff() {
        var actual = model.filtered("Безлим", "");
        Assertions.assertEquals(4, actual.size());
        Assertions.assertEquals(3600, model.revenue(actual));
        Assertions.assertEquals("900.00", model.average(actual));
        Assertions.assertEquals(2, model.countPeriod(actual, "День"));
        Assertions.assertEquals(3, model.countPeriod(actual, "Неделя"));
        Assertions.assertEquals(2, model.countPeriod(actual, "Месяц"));
        Assertions.assertEquals(4, model.countPeriod(actual, "Год"));
    }

    @Test
    void filterByNameIgnoringCase() {
        var actual = model.filtered("Все", "АННА");
        Assertions.assertEquals(2, actual.size());
        Assertions.assertEquals(2400, model.revenue(actual));
        Assertions.assertEquals("1200.00", model.average(actual));
        Assertions.assertEquals(1, model.countPeriod(actual, "День"));
        Assertions.assertEquals(1, model.countPeriod(actual, "Неделя"));
        Assertions.assertEquals(1, model.countPeriod(actual, "Месяц"));
        Assertions.assertEquals(2, model.countPeriod(actual, "Год"));
    }

    @Test
    void filterStart() {
        var actual = model.filtered("Старт", "");
        Assertions.assertEquals(3, actual.size());
        Assertions.assertEquals(900, model.revenue(actual));
        Assertions.assertEquals("300.00", model.average(actual));
        Assertions.assertEquals(1, model.countPeriod(actual, "День"));
        Assertions.assertEquals(2, model.countPeriod(actual, "Неделя"));
        Assertions.assertEquals(1, model.countPeriod(actual, "Месяц"));
        Assertions.assertEquals(2, model.countPeriod(actual, "Год"));
    }

    @Test
    void combinedFilters() {
        var actual = model.filtered("Безлим", "анна");
        Assertions.assertEquals(1, actual.size());
        Assertions.assertEquals(900, model.revenue(actual));
        Assertions.assertEquals("900.00", model.average(actual));
        Assertions.assertEquals(1, model.countPeriod(actual, "День"));
        Assertions.assertEquals(1, model.countPeriod(actual, "Неделя"));
        Assertions.assertEquals(1, model.countPeriod(actual, "Месяц"));
        Assertions.assertEquals(1, model.countPeriod(actual, "Год"));
    }

    @Test
    void emptySelection() {
        var actual = model.filtered("Все", "яяяя");
        Assertions.assertEquals(0, actual.size());
        Assertions.assertEquals(0, model.revenue(actual));
        Assertions.assertEquals("—", model.average(actual));
        Assertions.assertEquals(0, model.countPeriod(actual, "День"));
        Assertions.assertEquals(0, model.countPeriod(actual, "Неделя"));
        Assertions.assertEquals(0, model.countPeriod(actual, "Месяц"));
        Assertions.assertEquals(0, model.countPeriod(actual, "Год"));
    }

    @Test
    void topThree() {
        var actual = model.top3(model.filtered("Все", ""));
        var expected = List.of("Безлим — 4", "Оптимум — 3", "Старт — 3");
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void uniqueClients() {
        var actual = model.uniqueClients(model.filtered("Все", ""));
        var expected = 9;
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void uniqueAnna() {
        var actual = model.uniqueClients(model.filtered("Все", "анна"));
        var expected = 1;
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void topAnna() {
        var actual = model.top3(model.filtered("Все", "анна"));
        var expected = List.of("Безлим — 1", "Премиум — 1");
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void emptyTop() {
        var actual = model.top3(List.of());
        var expected = List.of();
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void emptyUnique() {
        var actual = model.uniqueClients(List.of());
        var expected = 0;
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void revenueStart() {
        var actual = model.revenueByTariff(model.filtered("Все", ""), "Старт");
        var expected = 900;
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void revenueOptimum() {
        var actual = model.revenueByTariff(model.filtered("Все", ""), "Оптимум");
        var expected = 1500;
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void revenueUnlimited() {
        var actual = model.revenueByTariff(model.filtered("Все", ""), "Безлим");
        var expected = 3600;
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void revenuePremium() {
        var actual = model.revenueByTariff(model.filtered("Все", ""), "Премиум");
        var expected = 3000;
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void invalidName() {
        var actual = model.tryAdd("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("ФИО"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void invalidSeries() {
        var actual = model.tryAdd("Егор Орлов", "451", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Серия"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void invalidPassport() {
        var actual = model.tryAdd("Егор Орлов", "4517", "12345", "450-010", "+79812223344", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Номер паспорта"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void invalidCode() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450001", "+79812223344", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Код"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void invalidPhonePrefix() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "89121234567", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Телефон"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void shortPhone() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+7912123456", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Телефон"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void invalidDateFormat() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "2026-12-03", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Дата"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void impossibleDate() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "32.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Дата"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void duplicatePhone() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79121234567", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Телефон"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void unknownTariff() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Другой");
        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual.startsWith("Тариф"));
        Assertions.assertEquals(12, model.total());
    }

    @Test
    void addValidSale() {
        var actual = model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум");
        Assertions.assertNull(actual);
        var sales = model.filtered("Все", "");
        Assertions.assertEquals(13, sales.size());
        Assertions.assertEquals(9500, model.revenue(sales));
        Assertions.assertEquals("730.77", model.average(sales));
        Assertions.assertEquals(5, model.countPeriod(sales, "День"));
        Assertions.assertEquals(9, model.countPeriod(sales, "Неделя"));
        Assertions.assertEquals(7, model.countPeriod(sales, "Месяц"));
        Assertions.assertEquals(12, model.countPeriod(sales, "Год"));
    }

}
