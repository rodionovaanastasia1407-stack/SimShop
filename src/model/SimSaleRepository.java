package model;

import java.util.List;

public interface SimSaleRepository {
    void save(SimSale sale);
    List<SimSale> findAll();
}
