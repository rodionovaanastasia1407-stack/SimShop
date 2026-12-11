import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import model.*;
import java.util.List;

import presenter.SimShopPresenter;
import view.SimShopView;

class PresenterTest {
    private static class TestView implements SimShopView {
        String filter = "Все", query = "", period = "Год", tariff = "Безлим";
        String[] form = {"Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
        int shown, total, revenue, count, tariffRevenue, unique;
        String average, error;
        List<SimSale> rows;
        List<String> top;
        List<Integer> numbers;
        public String[] formValues() { return form; }
        public String formTariff() { return "Оптимум"; }
        public String filterTariff() { return filter; }
        public String filterName() { return query; }
        public String statPeriod() { return period; }
        public String statTariff() { return tariff; }
        public void showTable(List<SimSale> list) { rows = list; }
        public void showRowNumbers(List<Integer> list) { numbers = list; }
        public void showStatus(int shown, int total, int revenue, String average) {
            this.shown = shown; this.total = total; this.revenue = revenue; this.average = average;
        }
        public void showPeriodCount(int n) { count = n; }
        public void showTariffRevenue(int n) { tariffRevenue = n; }
        public void showTop3(List<String> lines) { top = lines; }
        public void showUnique(int n) { unique = n; }
        public void showError(String message) { error = message; }
        public void clearError() { error = null; }
    }

    private TestView view;
    private SimShopPresenter presenter;

    @BeforeEach
    void setUp() {
        view = new TestView();
        presenter = new SimShopPresenter(new SimShopModel(), view);
        presenter.refresh();
    }

    @Test
    void initialView() {
        Assertions.assertEquals(12, view.rows.size());
        Assertions.assertEquals(9000, view.revenue);
        Assertions.assertEquals(9, view.unique);
    }

    @Test
    void filterChanged() {
        view.query = "АННА";
        presenter.onFilterChanged();
        Assertions.assertEquals(2, view.shown);
        Assertions.assertEquals(12, view.total);
        Assertions.assertEquals(2400, view.revenue);
        Assertions.assertEquals(List.of(1, 9), view.numbers);
        Assertions.assertEquals("1200.00", view.average);
        Assertions.assertEquals(List.of("Безлим — 1", "Премиум — 1"), view.top);
    }

    @Test
    void periodChanged() {
        view.query = "АННА";
        presenter.onFilterChanged();
        view.period = "День";
        presenter.onPeriodChanged();
        Assertions.assertEquals(1, view.count);
    }

    @Test
    void statTariffChanged() {
        view.query = "АННА";
        presenter.onFilterChanged();
        view.tariff = "Премиум";
        presenter.onStatTariffChanged();
        Assertions.assertEquals(1500, view.tariffRevenue);
    }

    @Test
    void emptyFilter() {
        view.query = "яяяя";
        presenter.onFilterChanged();
        Assertions.assertEquals(0, view.rows.size());
        Assertions.assertEquals("—", view.average);
        Assertions.assertEquals(0, view.unique);
        Assertions.assertEquals(0, view.tariffRevenue);
    }

    @Test
    void duplicateRejected() {
        view.form[4] = "+79121234567";
        presenter.onAdd();
        Assertions.assertNotNull(view.error);
        Assertions.assertTrue(view.error.startsWith("Телефон"));
        Assertions.assertEquals(12, view.total);
    }

    @Test
    void formChangeClearsError() {
        view.form[4] = "+79121234567";
        presenter.onAdd();
        view.form[4] = "+79812223344";
        presenter.onFormChanged();
        Assertions.assertNull(view.error);
    }

    @Test
    void validAdd() {
        presenter.onAdd();
        Assertions.assertEquals(13, view.total);
        Assertions.assertEquals(9500, view.revenue);
        Assertions.assertNull(view.error);
    }

}
