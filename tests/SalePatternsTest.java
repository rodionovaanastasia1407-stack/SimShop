import model.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SalePatternsTest {
    private SimShopModel model;
    private int notifications;

    @BeforeEach
    void setUp() {
        model = new SimShopModel();
        notifications = 0;
    }

    @Test
    void successfulAddNotifiesOnce() {
        model.addChangeListener(() -> notifications++);
        var error = model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                "+79812223344", "03.12.2026", "Оптимум");
        Assertions.assertNull(error);
        Assertions.assertEquals(1, notifications);
    }

    @Test
    void rejectedAddDoesNotNotify() {
        model.addChangeListener(() -> notifications++);
        var error = model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                "+79121234567", "03.12.2026", "Оптимум");
        Assertions.assertNotNull(error);
        Assertions.assertEquals(0, notifications);
    }

    @Test
    void removedListenerIsNotNotified() {
        SaleChangeListener listener = () -> notifications++;
        model.addChangeListener(listener);
        model.removeChangeListener(listener);
        model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                "+79812223344", "03.12.2026", "Оптимум");
        Assertions.assertEquals(0, notifications);
    }

    @Test
    void strategiesCanBeCombined() {
        var actual = model.filtered("Все", "").stream()
                .filter(SaleFilters.byTariff("Безлим")::test)
                .filter(SaleFilters.byName("АННА")::test).count();
        Assertions.assertEquals(1L, actual);
    }

    @Test
    void nullFormFieldIsRejected() {
        var form = new SaleFormData(null, "4517", "012345", "450-010",
                "+79812223344", "03.12.2026", "Оптимум");
        var actual = new SaleFormValidator().validate(form);
        Assertions.assertTrue(actual.startsWith("ФИО"));
    }
}
