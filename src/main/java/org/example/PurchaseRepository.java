package org.example;

import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface PurchaseRepository extends CrudRepository<Purchase, Long> {
    List<Purchase> findByWarehouse_WarehouseID(String warehouseID);
    List<Purchase> findByProduct_ProductID(String productID);
}