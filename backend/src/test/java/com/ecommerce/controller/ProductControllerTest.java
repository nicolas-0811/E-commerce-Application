package com.ecommerce.controller;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.Product;
import com.ecommerce.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import com.ecommerce.config.WebMvcTestConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ProductController.class)
@Import(WebMvcTestConfig.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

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
    void testGetAllProducts() throws Exception {
        List<Product> productList = Arrays.asList(product);
        Page<Product> productPage = new PageImpl<>(productList, PageRequest.of(0, 10), productList.size());
        when(productService.findAllActive(any(Pageable.class))).thenReturn(productPage);

        mockMvc.perform(get("/api/products")
                .param("page", "0")
                .param("size", "10")
                .param("sortBy", "id")
                .param("sortDir", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Test Product"))
                .andExpect(jsonPath("$.content[0].price").value(19.99))
                .andExpect(jsonPath("$.content[0].category").value("Electronics"));

        verify(productService).findAllActive(any(Pageable.class));
    }

    @Test
    void testGetAllProductsWithDefaultParameters() throws Exception {
        List<Product> productList = Arrays.asList(product);
        Page<Product> productPage = new PageImpl<>(productList, PageRequest.of(0, 10), productList.size());
        when(productService.findAllActive(any(Pageable.class))).thenReturn(productPage);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        verify(productService).findAllActive(any(Pageable.class));
    }

    @Test
    void testGetProductById() throws Exception {
        when(productService.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(19.99))
                .andExpect(jsonPath("$.category").value("Electronics"));

        verify(productService).findById(1L);
    }

    @Test
    void testGetProductByIdNotFound() throws Exception {
        when(productService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound());

        verify(productService).findById(999L);
    }

    @Test
    void testSearchProducts() throws Exception {
        List<Product> productList = Arrays.asList(product);
        Page<Product> productPage = new PageImpl<>(productList, PageRequest.of(0, 10), productList.size());
        when(productService.searchProducts(anyString(), anyString(), any(), any(), any(Pageable.class)))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products/search")
                .param("name", "Test")
                .param("category", "Electronics")
                .param("minPrice", "10")
                .param("maxPrice", "30")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1));

        verify(productService).searchProducts(eq("Test"), eq("Electronics"), 
                eq(new BigDecimal("10")), eq(new BigDecimal("30")), any(Pageable.class));
    }

    @Test
    void testSearchProductsWithNullParameters() throws Exception {
        List<Product> productList = Arrays.asList(product);
        Page<Product> productPage = new PageImpl<>(productList, PageRequest.of(0, 10), productList.size());
        when(productService.searchProducts(isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        verify(productService).searchProducts(isNull(), isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void testGetProductsByCategory() throws Exception {
        List<Product> productList = Arrays.asList(product);
        Page<Product> productPage = new PageImpl<>(productList, PageRequest.of(0, 10), productList.size());
        when(productService.findByCategory(anyString(), any(Pageable.class))).thenReturn(productPage);

        mockMvc.perform(get("/api/products/category/Electronics")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].category").value("Electronics"));

        verify(productService).findByCategory(eq("Electronics"), any(Pageable.class));
    }

    @Test
    void testGetCategories() throws Exception {
        List<String> categories = Arrays.asList("Electronics", "Books", "Clothing");
        when(productService.getCategories()).thenReturn(categories);

        mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Electronics"))
                .andExpect(jsonPath("$[1]").value("Books"))
                .andExpect(jsonPath("$[2]").value("Clothing"));

        verify(productService).getCategories();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetLowStockProducts() throws Exception {
        List<Product> lowStockProducts = Arrays.asList(product);
        when(productService.findLowStockProducts(10)).thenReturn(lowStockProducts);

        mockMvc.perform(get("/api/products/low-stock")
                .param("threshold", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(productService).findLowStockProducts(10);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetLowStockProductsWithDefaultThreshold() throws Exception {
        List<Product> lowStockProducts = Arrays.asList(product);
        when(productService.findLowStockProducts(10)).thenReturn(lowStockProducts);

        mockMvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(productService).findLowStockProducts(10);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void testGetLowStockProductsForbidden() throws Exception {
        mockMvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isForbidden());

        verify(productService, never()).findLowStockProducts(anyInt());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateProduct() throws Exception {
        when(productService.createProduct(any(ProductDto.class))).thenReturn(product);

        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(19.99));

        verify(productService).createProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateProductWithInvalidData() throws Exception {
        productDto.setName(""); // Invalid name
        when(productService.createProduct(any(ProductDto.class))).thenThrow(new RuntimeException("Invalid data"));

        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isBadRequest());

        // Service method should not be called when validation fails
        verify(productService, never()).createProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void testCreateProductForbidden() throws Exception {
        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isForbidden());

        verify(productService, never()).createProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateProduct() throws Exception {
        when(productService.updateProduct(eq(1L), any(ProductDto.class))).thenReturn(product);

        mockMvc.perform(put("/api/products/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).updateProduct(eq(1L), any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateProductNotFound() throws Exception {
        when(productService.updateProduct(eq(999L), any(ProductDto.class)))
                .thenThrow(new RuntimeException("Product not found"));

        mockMvc.perform(put("/api/products/999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isNotFound());

        verify(productService).updateProduct(eq(999L), any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void testUpdateProductForbidden() throws Exception {
        mockMvc.perform(put("/api/products/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isForbidden());

        verify(productService, never()).updateProduct(anyLong(), any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateStock() throws Exception {
        when(productService.updateStock(1L, 50)).thenReturn(product);

        mockMvc.perform(patch("/api/products/1/stock")
                .with(csrf())
                .param("quantity", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(productService).updateStock(1L, 50);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateStockNotFound() throws Exception {
        when(productService.updateStock(999L, 50)).thenThrow(new RuntimeException("Product not found"));

        mockMvc.perform(patch("/api/products/999/stock")
                .with(csrf())
                .param("quantity", "50"))
                .andExpect(status().isNotFound());

        verify(productService).updateStock(999L, 50);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void testUpdateStockForbidden() throws Exception {
        mockMvc.perform(patch("/api/products/1/stock")
                .with(csrf())
                .param("quantity", "50"))
                .andExpect(status().isForbidden());

        verify(productService, never()).updateStock(anyLong(), anyInt());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteProduct() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1")
                .with(csrf()))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteProductNotFound() throws Exception {
        doThrow(new RuntimeException("Product not found")).when(productService).deleteProduct(999L);

        mockMvc.perform(delete("/api/products/999")
                .with(csrf()))
                .andExpect(status().isNotFound());

        verify(productService).deleteProduct(999L);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void testDeleteProductForbidden() throws Exception {
        mockMvc.perform(delete("/api/products/1")
                .with(csrf()))
                .andExpect(status().isForbidden());

        verify(productService, never()).deleteProduct(anyLong());
    }
}
