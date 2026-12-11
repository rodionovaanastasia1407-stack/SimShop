package model;

import java.util.List;

public final class SaleFormValidator {
    private record Check(Rule rule, String value) {}

    public String validate(SaleFormData form) {
        var checks = List.of(
                new Check(new Rule("ФИО: минимум два слова из букв", Validators::isValidFullName), form.fullName()),
                new Check(new Rule("Серия паспорта: четыре цифры", Validators::isValidPassportSeries), form.series()),
                new Check(new Rule("Номер паспорта: шесть цифр", Validators::isValidPassportNumber), form.number()),
                new Check(new Rule("Код подразделения: формат 000-000", Validators::isValidDepartmentCode), form.code()),
                new Check(new Rule("Телефон: формат +7 и 10 цифр", Validators::isValidPhone), form.phone()),
                new Check(new Rule("Дата: существующая дата ДД.ММ.ГГГГ", Validators::isValidDate), form.dateText()),
                new Check(new Rule("Тариф: выберите значение из списка", value -> Tariff.find(value) != null), form.tariff())
        );
        for (Check check : checks) {
            if (!check.rule().accepts(check.value())) {
                return check.rule().message();
            }
        }
        return null;
    }
}
