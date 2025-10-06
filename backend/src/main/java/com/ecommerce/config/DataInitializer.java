package com.ecommerce.config;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        // Clear existing products to reinitialize with corrected image URLs
        if (productRepository.count() > 0) {
            logger.info("Clearing existing products to reinitialize with corrected image URLs...");
            productRepository.deleteAll();
        }

        logger.info("Initializing sample products...");

        // Electronics
        Product laptop = new Product();
        laptop.setName("MacBook Pro 16-inch");
        laptop.setDescription("Apple MacBook Pro with M2 chip, 16GB RAM, 512GB SSD");
        laptop.setPrice(new BigDecimal("2499.99"));
        laptop.setCategory("Electronics");
        laptop.setStockQuantity(10);
        laptop.setImageUrl(null);
        laptop.setIsActive(true);
        productRepository.save(laptop);

        Product phone = new Product();
        phone.setName("iPhone 15 Pro");
        phone.setDescription("Latest iPhone with A17 Pro chip and titanium design");
        phone.setPrice(new BigDecimal("999.99"));
        phone.setCategory("Electronics");
        phone.setStockQuantity(25);
        phone.setImageUrl(null);
        phone.setIsActive(true);
        productRepository.save(phone);

        Product headphones = new Product();
        headphones.setName("Sony WH-1000XM5");
        headphones.setDescription("Premium noise-canceling wireless headphones");
        headphones.setPrice(new BigDecimal("399.99"));
        headphones.setCategory("Electronics");
        headphones.setStockQuantity(15);
        headphones.setImageUrl(null);
        headphones.setIsActive(true);
        productRepository.save(headphones);

        Product tablet = new Product();
        tablet.setName("iPad Air");
        tablet.setDescription("Apple iPad Air with M2 chip and 10.9-inch display");
        tablet.setPrice(new BigDecimal("599.99"));
        tablet.setCategory("Electronics");
        tablet.setStockQuantity(20);
        tablet.setImageUrl(null);
        tablet.setIsActive(true);
        productRepository.save(tablet);

        Product smartwatch = new Product();
        smartwatch.setName("Apple Watch Series 9");
        smartwatch.setDescription("Latest Apple Watch with health monitoring features");
        smartwatch.setPrice(new BigDecimal("399.99"));
        smartwatch.setCategory("Electronics");
        smartwatch.setStockQuantity(30);
        smartwatch.setImageUrl(null);
        smartwatch.setIsActive(true);
        productRepository.save(smartwatch);

        // Books
        Product book1 = new Product();
        book1.setName("The Great Gatsby");
        book1.setDescription("Classic American novel by F. Scott Fitzgerald");
        book1.setPrice(new BigDecimal("12.99"));
        book1.setCategory("Books");
        book1.setStockQuantity(50);
        book1.setImageUrl(null);
        book1.setIsActive(true);
        productRepository.save(book1);

        Product book2 = new Product();
        book2.setName("Clean Code");
        book2.setDescription("A Handbook of Agile Software Craftsmanship by Robert C. Martin");
        book2.setPrice(new BigDecimal("45.99"));
        book2.setCategory("Books");
        book2.setStockQuantity(25);
        book2.setImageUrl(null);
        book2.setIsActive(true);
        productRepository.save(book2);

        Product book3 = new Product();
        book3.setName("Atomic Habits");
        book3.setDescription("An Easy & Proven Way to Build Good Habits & Break Bad Ones");
        book3.setPrice(new BigDecimal("16.99"));
        book3.setCategory("Books");
        book3.setStockQuantity(40);
        book3.setImageUrl(null);
        book3.setIsActive(true);
        productRepository.save(book3);

        Product book4 = new Product();
        book4.setName("Design Patterns");
        book4.setDescription("Elements of Reusable Object-Oriented Software");
        book4.setPrice(new BigDecimal("54.99"));
        book4.setCategory("Books");
        book4.setStockQuantity(20);
        book4.setImageUrl(null);
        book4.setIsActive(true);
        productRepository.save(book4);

        Product book5 = new Product();
        book5.setName("The Pragmatic Programmer");
        book5.setDescription("Your Journey To Mastery by David Thomas and Andrew Hunt");
        book5.setPrice(new BigDecimal("39.99"));
        book5.setCategory("Books");
        book5.setStockQuantity(30);
        book5.setImageUrl(null);
        book5.setIsActive(true);
        productRepository.save(book5);

        // Clothing
        Product shirt = new Product();
        shirt.setName("Classic Cotton T-Shirt");
        shirt.setDescription("Comfortable 100% cotton t-shirt in various colors");
        shirt.setPrice(new BigDecimal("19.99"));
        shirt.setCategory("Clothing");
        shirt.setStockQuantity(100);
        shirt.setImageUrl(null);
        shirt.setIsActive(true);
        productRepository.save(shirt);

        Product jeans = new Product();
        jeans.setName("Slim Fit Jeans");
        jeans.setDescription("Premium denim jeans with modern slim fit");
        jeans.setPrice(new BigDecimal("79.99"));
        jeans.setCategory("Clothing");
        jeans.setStockQuantity(60);
        jeans.setImageUrl(null);
        jeans.setIsActive(true);
        productRepository.save(jeans);

        Product hoodie = new Product();
        hoodie.setName("Fleece Hoodie");
        hoodie.setDescription("Warm and comfortable fleece hoodie for casual wear");
        hoodie.setPrice(new BigDecimal("49.99"));
        hoodie.setCategory("Clothing");
        hoodie.setStockQuantity(45);
        hoodie.setImageUrl(null);
        hoodie.setIsActive(true);
        productRepository.save(hoodie);

        Product sneakers = new Product();
        sneakers.setName("Running Sneakers");
        sneakers.setDescription("Comfortable running shoes with breathable mesh");
        sneakers.setPrice(new BigDecimal("89.99"));
        sneakers.setCategory("Clothing");
        sneakers.setStockQuantity(35);
        sneakers.setImageUrl(null);
        sneakers.setIsActive(true);
        productRepository.save(sneakers);

        // Home & Garden
        Product lamp = new Product();
        lamp.setName("Modern Table Lamp");
        lamp.setDescription("Elegant LED table lamp with adjustable brightness");
        lamp.setPrice(new BigDecimal("59.99"));
        lamp.setCategory("Home & Garden");
        lamp.setStockQuantity(20);
        lamp.setImageUrl(null);
        lamp.setIsActive(true);
        productRepository.save(lamp);

        Product plant = new Product();
        plant.setName("Monstera Deliciosa");
        plant.setDescription("Large indoor plant perfect for home decoration");
        plant.setPrice(new BigDecimal("29.99"));
        plant.setCategory("Home & Garden");
        plant.setStockQuantity(15);
        plant.setImageUrl(null);
        plant.setIsActive(true);
        productRepository.save(plant);

        Product pillow = new Product();
        pillow.setName("Decorative Throw Pillow");
        pillow.setDescription("Soft decorative pillow with geometric pattern");
        pillow.setPrice(new BigDecimal("24.99"));
        pillow.setCategory("Home & Garden");
        pillow.setStockQuantity(40);
        pillow.setImageUrl(null);
        pillow.setIsActive(true);
        productRepository.save(pillow);

        // Sports & Outdoors
        Product yoga = new Product();
        yoga.setName("Yoga Mat");
        yoga.setDescription("Non-slip yoga mat for exercise and meditation");
        yoga.setPrice(new BigDecimal("34.99"));
        yoga.setCategory("Sports & Outdoors");
        yoga.setStockQuantity(25);
        yoga.setImageUrl(null);
        yoga.setIsActive(true);
        productRepository.save(yoga);

        Product water = new Product();
        water.setName("Insulated Water Bottle");
        water.setDescription("Stainless steel water bottle that keeps drinks cold for 24 hours");
        water.setPrice(new BigDecimal("19.99"));
        water.setCategory("Sports & Outdoors");
        water.setStockQuantity(50);
        water.setImageUrl(null);
        water.setIsActive(true);
        productRepository.save(water);

        Product backpack = new Product();
        backpack.setName("Hiking Backpack");
        backpack.setDescription("Durable 40L hiking backpack with multiple compartments");
        backpack.setPrice(new BigDecimal("79.99"));
        backpack.setCategory("Sports & Outdoors");
        backpack.setStockQuantity(20);
        backpack.setImageUrl(null);
        backpack.setIsActive(true);
        productRepository.save(backpack);

        Product bike = new Product();
        bike.setName("Mountain Bike");
        bike.setDescription("21-speed mountain bike with aluminum frame");
        bike.setPrice(new BigDecimal("299.99"));
        bike.setCategory("Sports & Outdoors");
        bike.setStockQuantity(8);
        bike.setImageUrl(null);
        bike.setIsActive(true);
        productRepository.save(bike);

        logger.info("Successfully initialized {} sample products!", productRepository.count());
    }
}