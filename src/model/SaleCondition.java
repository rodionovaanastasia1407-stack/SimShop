package model;

@FunctionalInterface
public interface SaleCondition {
    boolean test(SimSale sale);
}
