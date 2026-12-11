package model;
import java.time.*;
import java.time.format.*;
public final class Validators {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
    private Validators() {}
    private static boolean matches(String s, String pattern) { return s != null && s.matches(pattern); }
    public static boolean isValidFullName(String s) { return matches(s, "^\\p{L}+(?:-\\p{L}+)*(?: +\\p{L}+(?:-\\p{L}+)*)+$"); }
    public static boolean isValidPassportSeries(String s) { return matches(s, "^[0-9]{4}$"); }
    public static boolean isValidPassportNumber(String s) { return matches(s, "^[0-9]{6}$"); }
    public static boolean isValidDepartmentCode(String s) { return matches(s, "^[0-9]{3}-[0-9]{3}$"); }
    public static boolean isValidPhone(String s) { return matches(s, "^\\+7[0-9]{10}$"); }
    public static boolean isValidDate(String s) {
        if (!matches(s, "^[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}$")) return false;
        try { return LocalDate.parse(s, DATE).getYear() > 0; } catch (DateTimeParseException e) { return false; }
    }
}
