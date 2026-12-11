package model;

import java.util.function.Predicate;

public record Rule(String message, Predicate<String> condition) {
    public boolean accepts(String value) {
        return condition.test(value);
    }
}
