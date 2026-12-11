package model;

import java.util.ArrayList;
import java.util.List;

public class InMemorySimSaleRepository implements SimSaleRepository {
    private final List<SimSale> sales = new ArrayList<>();

    @Override
    public void save(SimSale sale) {
        sales.add(sale);
    }

    @Override
    public List<SimSale> findAll() {
        return List.copyOf(sales);
    }
}
