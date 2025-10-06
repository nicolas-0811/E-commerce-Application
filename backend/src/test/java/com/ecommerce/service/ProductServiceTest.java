package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private ProductDto productDto;

    @BeforeEach
    void setUp() {
        product = new Product("Test Product", "Test Description", new BigDecimal("19.99"), 100, "Electronics");
        product.setId(1L);
        product.setImageUrl("http://example.com/image.jpg");
        product.setIsActive(true);

        productDto = new ProductDto();
        productDto.setName("Test Product");
        productDto.setDescription("Test Description");
        productDto.setPrice(new BigDecimal("19.99"));
        productDto.setStockQuantity(100);
        productDto.setCategory("Electronics");
        productDto.setImageUrl("http://example.com/image.jpg");
        productDto.setIsActive(true);
    }

    @Test
    void testCreateProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product result = productService.createProduct(productDto);

        assertNotNull(result);
        assertEquals(productDto.getName(), result.getName());
        assertEquals(productDto.getDescription(), result.getDescription());
        assertEquals(productDto.getPrice(), result.getPrice());
        assertEquals(productDto.getStockQuantity(), result.getStockQuantity());
        assertEquals(productDto.getCategory(), result.getCategory());
        assertEquals(productDto.getImageUrl(), result.getImageUrl());
        assertEquals(productDto.getIsActive(), result.getIsActive());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testCreateProductWithNullIsActive() {
        productDto.setIsActive(null);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product result = productService.createProduct(productDto);

        assertNotNull(result);
        assertTrue(result.getIsActive()); // Should default to true

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testFindById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(product, result.get());
        verify(productRepository).findById(1L);
    }

    @Test
    void testFindByIdNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.findById(999L);

        assertFalse(result.isPresent());
        verify(productRepository).findById(999L);
    }

    @Test
    void testFindAll() {
        List<Product> products = Arrays.asList(product);
        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.findAll();

        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findAll();
    }

    @Test
    void testFindAllActive() {
        List<Product> activeProducts = Arrays.asList(product);
        when(productRepository.findByIsActiveTrue()).thenReturn(activeProducts);

        List<Product> result = productService.findAllActive();

        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByIsActiveTrue();
    }

    @Test
    void testFindAllActiveWithPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
        when(productRepository.findByIsActiveTrue(pageable)).thenReturn(productPage);

        Page<Product> result = productService.findAllActive(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));
        verify(productRepository).findByIsActiveTrue(pageable);
    }

    @Test
    void testFindByCategory() {
        List<Product> electronics = Arrays.asList(product);
        when(productRepository.findByCategory("Electronics")).thenReturn(electronics);

        List<Product> result = productService.findByCategory("Electronics");

        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByCategory("Electronics");
    }

    @Test
    void testFindByCategoryWithPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
        when(productRepository.findByCategory("Electronics", pageable)).thenReturn(productPage);

        Page<Product> result = productService.findByCategory("Electronics", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));
        verify(productRepository).findByCategory("Electronics", pageable);
    }

    @Test
    void testSearchByName() {
        List<Product> searchResults = Arrays.asList(product);
        when(productRepository.findByNameContainingIgnoreCase("Test")).thenReturn(searchResults);

        List<Product> result = productService.searchByName("Test");

        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByNameContainingIgnoreCase("Test");
    }

    @Test
    void testSearchByNameWithPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
        when(productRepository.findByNameContainingIgnoreCase("Test", pageable)).thenReturn(productPage);

        Page<Product> result = productService.searchByName("Test", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));
        verify(productRepository).findByNameContainingIgnoreCase("Test", pageable);
    }

    @Test
    void testFindByPriceRange() {
        List<Product> priceRangeResults = Arrays.asList(product);
        BigDecimal minPrice = new BigDecimal("10.00");
        BigDecimal maxPrice = new BigDecimal("30.00");
        when(productRepository.findByPriceBetween(minPrice, maxPrice)).thenReturn(priceRangeResults);

        List<Product> result = productService.findByPriceRange(minPrice, maxPrice);

        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByPriceBetween(minPrice, maxPrice);
    }

    @Test
    void testFindByPriceRangeWithPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
        BigDecimal minPrice = new BigDecimal("10.00");
        BigDecimal maxPrice = new BigDecimal("30.00");
        when(productRepository.findByPriceBetween(minPrice, maxPrice, pageable)).thenReturn(productPage);

        Page<Product> result = productService.findByPriceRange(minPrice, maxPrice, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));
        verify(productRepository).findByPriceBetween(minPrice, maxPrice, pageable);
    }

    @Test
    void testSearchProducts() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
        String name = "Test";
        String category = "Electronics";
        BigDecimal minPrice = new BigDecimal("10.00");
        BigDecimal maxPrice = new BigDecimal("30.00");
        when(productRepository.searchProducts(name, category, minPrice, maxPrice, pageable)).thenReturn(productPage);

        Page<Product> result = productService.searchProducts(name, category, minPrice, maxPrice, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));
        verify(productRepository).searchProducts(name, category, minPrice, maxPrice, pageable);
    }

    @Test
    void testGetCategories() {
        List<String> categories = Arrays.asList("Electronics", "Books", "Clothing");
        when(productRepository.findDistinctCategories()).thenReturn(categories);

        List<String> result = productService.getCategories();

        assertEquals(3, result.size());
        assertTrue(result.contains("Electronics"));
        assertTrue(result.contains("Books"));
        assertTrue(result.contains("Clothing"));
        verify(productRepository).findDistinctCategories();
    }

    @Test
    void testUpdateProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product result = productService.updateProduct(1L, productDto);

        assertNotNull(result);
        assertEquals(productDto.getName(), result.getName());
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testUpdateProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.updateProduct(999L, productDto);
        });

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testUpdateProductWithNullIsActive() {
        productDto.setIsActive(null);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product result = productService.updateProduct(1L, productDto);

        assertNotNull(result);
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testDeleteProduct() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void testDeleteProductNotFound() {
        when(productRepository.existsById(999L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.deleteProduct(999L);
        });

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository).existsById(999L);
        verify(productRepository, never()).deleteById(anyLong());
    }

    @Test
    void testUpdateStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product result = productService.updateStock(1L, 50);

        assertNotNull(result);
        assertEquals(50, result.getStockQuantity());
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testUpdateStockProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.updateStock(999L, 50);
        });

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testDecreaseStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        productService.decreaseStock(1L, 10);

        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testDecreaseStockProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.decreaseStock(999L, 10);
        });

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testIncreaseStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        productService.increaseStock(1L, 10);

        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testIncreaseStockProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.increaseStock(999L, 10);
        });

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testFindLowStockProducts() {
        List<Product> lowStockProducts = Arrays.asList(product);
        when(productRepository.findByStockQuantityLessThanEqual(10)).thenReturn(lowStockProducts);

        List<Product> result = productService.findLowStockProducts(10);

        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByStockQuantityLessThanEqual(10);
    }
}
