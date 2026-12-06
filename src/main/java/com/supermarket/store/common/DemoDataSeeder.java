package com.supermarket.store.common;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.store.grocery.entity.Category;
import com.supermarket.store.grocery.entity.Product;
import com.supermarket.store.grocery.repository.CategoryRepository;
import com.supermarket.store.grocery.repository.ProductRepository;
import com.supermarket.store.stock.entity.Stock;
import com.supermarket.store.stock.repository.StockRepository;

@Component
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final StockRepository stocks;

    public DemoDataSeeder(
            CategoryRepository categories,
            ProductRepository products,
            StockRepository stocks) {
        this.categories = categories;
        this.products = products;
        this.stocks = stocks;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (products.count() > 0) {
            logger.info("Demo data seeding skipped because the product catalog is not empty");
            return;
        }

        Category produce = getOrCreateCategory("Produce", "Fresh fruits and vegetables");
        Category dairy = getOrCreateCategory("Dairy & Eggs", "Milk, dairy products, and eggs");
        Category pantry = getOrCreateCategory("Pantry", "Staples and packaged groceries");

        List<SeedProduct> seedProducts = List.of(
                new SeedProduct(produce, "APL-001", "Apples", "Fresh red apples", "1.99", 80, 15),
                new SeedProduct(produce, "BAN-001", "Bananas", "Ripe bananas", "0.79", 100, 20),
                new SeedProduct(produce, "ORG-001", "Oranges", "Juicy oranges", "1.49", 50, 10),
                new SeedProduct(dairy, "MLK-001", "Whole Milk", "One litre whole milk", "3.49", 40, 10),
                new SeedProduct(dairy, "EGG-001", "Large Eggs", "Pack of twelve eggs", "4.29", 35, 8),
                new SeedProduct(pantry, "BRD-001", "Whole Wheat Bread", "Whole wheat loaf", "2.99", 30, 6),
                new SeedProduct(pantry, "RIC-001", "Basmati Rice", "One kilogram basmati rice", "12.99", 25, 5),
                new SeedProduct(pantry, "PAS-001", "Pasta", "Dried durum wheat pasta", "1.79", 45, 10),
                new SeedProduct(pantry, "OLV-001", "Olive Oil", "Extra virgin olive oil", "8.49", 20, 4),
                new SeedProduct(pantry, "BEA-001", "Black Beans", "Canned black beans", "1.29", 60, 12));

        for (SeedProduct seed : seedProducts) {
            addProduct(seed);
        }
        logger.info("Loaded demo data: {} categories and {} products", 3, seedProducts.size());
    }

    private Category getOrCreateCategory(String name, String description) {
        return categories.findByName(name).orElseGet(() -> {
            Category category = new Category();
            category.setName(name);
            category.setDescription(description);
            return categories.save(category);
        });
    }

    private void addProduct(SeedProduct seed) {
        Product product = new Product();
        product.setSku(seed.sku());
        product.setName(seed.name());
        product.setDescription(seed.description());
        product.setPrice(new BigDecimal(seed.price()));
        product.setCategory(seed.category());
        product.setActive(true);
        product = products.save(product);

        Stock stock = new Stock();
        stock.setProduct(product);
        stock.setQuantity(seed.quantity());
        stock.setReorderLevel(seed.reorderLevel());
        stocks.save(stock);
    }

    private record SeedProduct(
            Category category,
            String sku,
            String name,
            String description,
            String price,
            int quantity,
            int reorderLevel) {
    }
}
