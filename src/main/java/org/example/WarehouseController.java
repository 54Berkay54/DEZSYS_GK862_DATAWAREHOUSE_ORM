package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping(path="/warehouse")
public class WarehouseController {

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    // Alle Warehouses
    @GetMapping(path="/all")
    public Iterable<Warehouse> getAll() {
        return warehouseRepository.findAll();
    }

    // Warehouse per ID
    @GetMapping("/{warehouseID}")
    public Optional<Warehouse> getWarehouseById(@PathVariable String warehouseID) {
        return warehouseRepository.findByWarehouseID(warehouseID);
    }

    // Einzelnes Produkt eines Warehouses
    @GetMapping("/{warehouseID}/product/{productID}")
    public Object getProductFromWarehouse(@PathVariable String warehouseID, @PathVariable String productID) {
        return warehouseRepository.findByWarehouseID(warehouseID)
                .map(w -> w.getProductData().stream()
                        .filter(p -> p.getProductID().equals(productID))
                        .findFirst()
                        .orElse(null))
                .orElse(null);
    }

    // Warehouse hinzufügen
    @PostMapping(path="/add")
    public String addWarehouse(@RequestBody Warehouse warehouse) {
        warehouseRepository.save(warehouse);
        return "Warehouse Saved";
    }

    // Warehouse updaten
    @PutMapping(path="/update/{warehouseID}")
    public String updateWarehouse(@PathVariable String warehouseID, @RequestBody Warehouse newData) {
        return warehouseRepository.findByWarehouseID(warehouseID).map(w -> {
            w.setWarehouseName(newData.getWarehouseName());
            w.setWarehouseAddress(newData.getWarehouseAddress());
            w.setWarehouseCity(newData.getWarehouseCity());
            w.setWarehouseCountry(newData.getWarehouseCountry());
            warehouseRepository.save(w);
            return "Updated";
        }).orElse("Not Found");
    }

    // Warehouse löschen
    @DeleteMapping(path="/delete/{id}")
    public String deleteWarehouse(@PathVariable Long id) {
        warehouseRepository.deleteById(id);
        return "Gelöscht";
    }

    // Alle Purchases
    @GetMapping("/purchases/all")
    public Iterable<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    // Purchases eines Warehouses
    @GetMapping("/{warehouseID}/purchases")
    public Object getPurchasesByWarehouse(@PathVariable String warehouseID) {
        return purchaseRepository.findByWarehouse_WarehouseID(warehouseID);
    }
}