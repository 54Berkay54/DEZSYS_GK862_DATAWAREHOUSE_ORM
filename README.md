# DEZSYS_GK81_WAREHOUSE_ORM

Verfasser: **Berkay Genc**
Datum: **10.03.2026**

## Introduction

This exercise is intended to demonstrate the interaction between a programming language (Java) and a persistance layer (MySQL, PostgreSQL).

First you should follow the Spring tutorial ["Accessing data with MySQL"](https://spring.io/guides/gs/accessing-data-mysql) and document all important steps in your protocol. Don't forget to make notes about all problems occured during the setup. Afterwards you should extend the data model of the example and adapt it for a Data Warehouse application (data structure see below). One relation between the entities Datawarehouse and Products is required in this example. Please read the documentation how you implementation entity relations using the ORM model.

Document all individual implementation steps and any problems that arise in a log (Markdown).  
Create a GITHUB repository for this project and add the link to it in the comments.

## Requirements

*   MySQL DMS
     *  Local MySQL Service   
     *  MySQL Docker Container
*   Gradle 8 or higher  
*   Java SDK 18 or higher  
     
## Wichtige Codeblöcke
### Grundlagen
In dieser Phase wurde die Konnektivität zur Datenbank hergestellt und das Prinzip des Object-Relational Mapping (ORM) anhand eines einfachen Beispiels validiert.

**Datenbank-Konfiguration** (`application.properties`)
``` java
spring.application.name=demo
spring.jpa.hibernate.ddl-auto=update
spring.datasource.url=jdbc:mysql://localhost:3308/database
spring.datasource.username=root
spring.datasource.password=password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```
**`User.java` (Entity)**
``` java
@Entity
public class User {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Integer id;

	private String name;

	private String email;
	
	// Getter & Setter Methoden
```

**MainController.java (User Management)**
``` java
@PostMapping(path="/add") // Map ONLY POST Requests
	public @ResponseBody String addNewUser (@RequestParam String name, @RequestParam String email) {
		
		User n = new User();
		n.setName(name);
		n.setEmail(email);
		userRepository.save(n);
		return "Saved";
	}
```

Die XML-Struktur wurde in ein relationales Modell übersetzt. Hierbei wurde eine @OneToMany Relation zwischen Warehouse und Product gewählt.

**Warehouse.java (Entity)**
``` java
@Entity
public class Warehouse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String warehouseID; // z.B. "001"
    private String warehouseName;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "warehouse_internal_id") 
    private List<Product> productData;
    // Getter und Setter...
}
```

### Erweiterte Grundlagen

**Repository Erweiterungen & CRUD**

WarehouseRepository.java (Repository)
``` java
public interface WarehouseRepository extends CrudRepository<Warehouse, Long> {
    Optional<Warehouse> findByWarehouseID(String warehouseID);
}
```

WarehouseController.java (Update & Filter Logik)
``` java
@GetMapping("/{warehouseID}/product/{productID}")
    public Object getProductFromWarehouse(@PathVariable String warehouseID, @PathVariable String productID) {
        return warehouseRepository.findByWarehouseID(warehouseID)
                .map(w -> w.getProductData().stream()
                        .filter(p -> p.getProductID().equals(productID))
                        .findFirst()
                        .orElse(null))
                .orElse(null);
    }
```

**Customer Purchase Model**

Nun wird eine `Purchase`-Entity eingeführt, damit man Verkäufe dokumentieren kann

`Purchase.java` **Entity**
``` java
@Entity
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String dateTime;
    private Integer amount;
    private String warehouseID;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
```

### Vertiefung

Nun wird in der `Main.java` ein CommandLineRunner implementiert, der die benötigten Daten generiert

`Main.java` - CommandLineRunner **(Data Seeding)**
``` java
@Bean
public CommandLineRunner demo(PurchaseRepository purchaseRepository, ProductRepository productRepository) {
    return (args) -> {
        purchaseRepository.deleteAll();
        productRepository.deleteAll();

        Product p1 = new Product(); // Beispiel Produkt Erstellung
        p1.setProductID("P-100");
        p1.setProductName("Gaming Laptop");
        productRepository.save(p1);

        for (int i = 0; i < 50; i++) {
            Purchase purchase = new Purchase();
            purchase.setAmount((int) (Math.random() * 2) + 1);
            purchase.setProduct(p1);
            purchaseRepository.save(purchase);
        }
    };
}
```

**LLM Integration mit Ollama**

Die Anbindung an das lokale Modell phi3 erfolgt über einen HTTP-POST Request an die Ollama API.

``` java
@GetMapping
    public String getForecast() {
        Iterable<Purchase> purchases = purchaseRepository.findAll();
        StringBuilder data = new StringBuilder();
        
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
```



## Important Commands. 

*   Use gradle to build the application  
     `gradle clean`   
     `gradle bootRun`   

*   Connect to MySQL Shell  
     `mysqlsh <username>@localhost`   

*   MySQL Shell Commands  
     `show databases; // list all local databases `   
     `use example;  // switch to a local database "example" `   
     `show tables;           // list all of current database   `   
     `create table example;   // create a SQL table with the name "example"   ` 


## Questions

**What is ORM and how is JPA used?**

ORM (Object-Relational Mapping) is just a fancy way of saying "I want my Java objects to map directly to my database tables." Instead of writing a million lines of SQL, you just deal with Java.

JPA (Jakarta Persistence API) is the official "rulebook" or interface for how this should work in Java. It doesn't do the heavy lifting itself—it needs a provider like Hibernate to actually move the data.

**What is the application.properties used for and where must it be stored?**  
This is your app's config center. You use it to tell Spring Boot:
- Where the DB is: (The URL, like `jdbc:mysql://localhost:3306/mydb`).
- Credentials: Username and password.
- Hibernate behavior: Like `hibernate.ddl-auto=update`, which tells the app to automatically create your tables if they don't exist.

It must be in `src/main/resources`. If you put it anywhere else, Spring won't find it and your app will crash because it won't know how to connect to the database.

**Which annotations are frequently used for entity types? Which key points must be observed?**   
- `@Entity`: Tells JPA "Hey, make a table for this class."
- `@Id`: Every table needs a primary key. This marks which field is the ID.
- `@GeneratedValue`: Usually paired with @Id. It tells the DB to handle the ID numbers for you (like auto-increment).
- `@Column`: You only need this if you want to rename the column or set a character limit.

**What methods do you need for CRUD operations?**  
- Create/Update: `save(entity)`
- Read: `findById(id)` or `findAll()`.
- Delete: `deleteById(id)`.

## Links & Further Resources

* Object Relational Mapping (ORM) Data Access:   
   https://docs.spring.io/spring-framework/reference/data-access/orm.html
* Accessing data with MySQL.  
   https://spring.io/guides/gs/accessing-data-mysql
* Accessing Data with JPA   
   https://spring.io/guides/gs/accessing-data-jpa
* Difference between Hibernate and Spring Data:  
   https://dzone.com/articles/what-is-the-difference-between-hibernate-and-sprin-1
* Introduction Hibernate:   
   https://vicksheet.medium.com/getting-started-with-hibernate-an-introduction-to-the-orm-framework-for-java-applications-fd97af01b7a6
* Video:   
   https://www.youtube.com/watch?v=NC-1j1grMPI&ab_channel=ManningPublications