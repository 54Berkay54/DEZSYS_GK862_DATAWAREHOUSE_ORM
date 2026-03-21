package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.*;

@RestController
@RequestMapping("/forecast")
public class ForecastController {

    @Autowired
    private PurchaseRepository purchaseRepository;

    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";

    @GetMapping
    public String getForecast() throws Exception {

        Iterable<Purchase> purchases = purchaseRepository.findAll();
        StringBuilder data = new StringBuilder();

        for (Purchase p : purchases) {
            data.append(String.format(
                    "Datum: %s | Warehouse: %s | Produkt: %s | Kategorie: %s | Menge: %d\n",
                    p.getDateTime(),
                    p.getWarehouse() != null ? p.getWarehouse().getWarehouseID() : "unbekannt",
                    p.getProduct() != null ? p.getProduct().getProductName() : "unbekannt",
                    p.getProduct() != null ? p.getProduct().getProductCategory() : "unbekannt",
                    p.getAmount()
            ));
        }

        String prompt = "Du bist ein Verkaufsanalyst. Hier sind Verkaufsdaten der letzten Wochen:\\n"
                + data.toString().replace("\n", "\\n").replace("\"", "\\\"")
                + "\\n\\nErstelle eine strukturierte Prognose der Verkaufszahlen fuer die naechsten 3 Monate."
                + " Gib die Prognose pro Warehouse (001 Linz, 002 Wien) und pro Produktkategorie aus."
                + " Begruende deine Prognose kurz.";

        String requestBody = "{"
                + "\"model\": \"llama3\","
                + "\"prompt\": \"" + prompt + "\","
                + "\"stream\": false"
                + "}";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OLLAMA_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}