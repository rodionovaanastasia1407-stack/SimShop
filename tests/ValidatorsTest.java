import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import model.*;
import java.util.List;

class ValidatorsTest {
    @Test
    void leapYear() {
        var actual = Validators.isValidDate("29.02.2024");
        Assertions.assertEquals(true, actual);
    }

    @Test
    void nonLeapYear() {
        var actual = Validators.isValidDate("29.02.2026");
        Assertions.assertEquals(false, actual);
    }

    @Test
    void nullPhone() {
        var actual = Validators.isValidPhone(null);
        Assertions.assertEquals(false, actual);
    }

    @Test
    void hyphenatedName() {
        var actual = Validators.isValidFullName("Анна-Мария Смирнова");
        Assertions.assertEquals(true, actual);
    }

    @Test
    void validSeries() {
        var actual = Validators.isValidPassportSeries("4517");
        Assertions.assertEquals(true, actual);
    }

    @Test
    void leadingZeroPassport() {
        var actual = Validators.isValidPassportNumber("012345");
        Assertions.assertEquals(true, actual);
    }

    @Test
    void validCode() {
        var actual = Validators.isValidDepartmentCode("450-010");
        Assertions.assertEquals(true, actual);
    }

    @Test
    void validPhone() {
        var actual = Validators.isValidPhone("+79812223344");
        Assertions.assertEquals(true, actual);
    }

}
