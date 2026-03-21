package org.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    public CommandLineRunner demo(WarehouseRepository warehouseRepository, PurchaseRepository purchaseRepository, ProductRepository productRepository) {
        return (args) -> {

            if (warehouseRepository.count() > 0) return;

            // --- Warehouse 1: Linz ---
            Warehouse w1 = new Warehouse();
            w1.setWarehouseID("001");
            w1.setWarehouseName("Linz Bahnhof");
            w1.setWarehouseAddress("Bahnhofsstrasse 27/9");
            w1.setWarehousePostalCode("4020");
            w1.setWarehouseCity("Linz");
            w1.setWarehouseCountry("Austria");
            w1.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            Product p1 = new Product();
            p1.setProductID("00-443175");
            p1.setProductName("Bio Orangensaft Sonne");
            p1.setProductCategory("Getraenk");
            p1.setProductQuantity(2500);
            p1.setProductUnit("Packung 1L");

            Product p2 = new Product();
            p2.setProductID("00-871895");
            p2.setProductName("Bio Apfelsaft Gold");
            p2.setProductCategory("Getraenk");
            p2.setProductQuantity(3420);
            p2.setProductUnit("Packung 1L");

            Product p3 = new Product();
            p3.setProductID("00-112233");
            p3.setProductName("Vollmilch Frisch");
            p3.setProductCategory("Milchprodukt");
            p3.setProductQuantity(1800);
            p3.setProductUnit("Flasche 1L");

            Product p4 = new Product();
            p4.setProductID("00-445566");
            p4.setProductName("Butter Alpenland");
            p4.setProductCategory("Milchprodukt");
            p4.setProductQuantity(950);
            p4.setProductUnit("Packung 250g");

            Product p5 = new Product();
            p5.setProductID("00-778899");
            p5.setProductName("Vollkornbrot Classic");
            p5.setProductCategory("Backware");
            p5.setProductQuantity(600);
            p5.setProductUnit("Laib 500g");

            w1.setProductData(Arrays.asList(p1, p2, p3, p4, p5));
            warehouseRepository.save(w1);

            // --- Warehouse 2: Wien ---
            Warehouse w2 = new Warehouse();
            w2.setWarehouseID("002");
            w2.setWarehouseName("Wien Zentrum");
            w2.setWarehouseAddress("Mariahilfer Strasse 10");
            w2.setWarehousePostalCode("1060");
            w2.setWarehouseCity("Wien");
            w2.setWarehouseCountry("Austria");
            w2.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            Product p6 = new Product();
            p6.setProductID("00-321001");
            p6.setProductName("Mineralwasser Still");
            p6.setProductCategory("Getraenk");
            p6.setProductQuantity(5000);
            p6.setProductUnit("Flasche 0.5L");

            Product p7 = new Product();
            p7.setProductID("00-321002");
            p7.setProductName("Cola Classic");
            p7.setProductCategory("Getraenk");
            p7.setProductQuantity(4200);
            p7.setProductUnit("Dose 0.33L");

            Product p8 = new Product();
            p8.setProductID("00-321003");
            p8.setProductName("Joghurt Natur");
            p8.setProductCategory("Milchprodukt");
            p8.setProductQuantity(2100);
            p8.setProductUnit("Becher 200g");

            Product p9 = new Product();
            p9.setProductID("00-321004");
            p9.setProductName("Kaese Gouda");
            p9.setProductCategory("Milchprodukt");
            p9.setProductQuantity(1300);
            p9.setProductUnit("Stueck 400g");

            Product p10 = new Product();
            p10.setProductID("00-321005");
            p10.setProductName("Toastbrot Weiss");
            p10.setProductCategory("Backware");
            p10.setProductQuantity(800);
            p10.setProductUnit("Packung 500g");

            w2.setProductData(Arrays.asList(p6, p7, p8, p9, p10));
            warehouseRepository.save(w2);

            System.out.println("Seed-Daten gespeichert: 2 Warehouses, 10 Produkte");

            Warehouse wh1 = warehouseRepository.findByWarehouseID("001").get();
            Warehouse wh2 = warehouseRepository.findByWarehouseID("002").get();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            int[] amountsWh1 = {120, 85, 200, 45, 310, 95, 150, 60, 275, 40, 180, 75, 230, 55, 165};
            int[] amountsWh2 = {300, 420, 90, 135, 510, 280, 375, 110, 195, 450, 85, 320, 145, 490, 70};

            // 15 Purchases für Warehouse 1 (Linz)
            for (int i = 0; i < 15; i++) {
                Purchase purchase = new Purchase();
                purchase.setDateTime(LocalDateTime.now().minusHours(i * 3).format(formatter));
                purchase.setAmount(amountsWh1[i]);
                purchase.setWarehouse(wh1);
                purchase.setProduct(wh1.getProductData().get(i % 5));
                purchaseRepository.save(purchase);
            }

            // 15 Purchases für Warehouse 2 (Wien)
            for (int i = 0; i < 15; i++) {
                Purchase purchase = new Purchase();
                purchase.setDateTime(LocalDateTime.now().minusHours(i * 2).format(formatter));
                purchase.setAmount(amountsWh2[i]);
                purchase.setWarehouse(wh2);
                purchase.setProduct(wh2.getProductData().get(i % 5));
                purchaseRepository.save(purchase);
            }

            System.out.println("30 Purchases gespeichert!");
        };
    }
}