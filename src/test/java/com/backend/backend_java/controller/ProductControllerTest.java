package com.backend.backend_java.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.backend.backend_java.entity.Product;
import com.backend.backend_java.payloads.ProductDTO;
import com.backend.backend_java.payloads.ProductResponse;
import com.backend.backend_java.service.ProductService;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private Product product;
    private ProductDTO productDTO;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setProductId(1L);
        product.setProductName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(100.0);

        productDTO = new ProductDTO();
        productDTO.setProductId(1L);
        productDTO.setProductName("Test Product");

        List<ProductDTO> productDTOs = Arrays.asList(productDTO);
        productResponse = new ProductResponse();
        productResponse.setContent(productDTOs);
        productResponse.setPageNumber(0);
        productResponse.setPageSize(10);
        productResponse.setTotalElements(1L);
        productResponse.setTotalPages(1);
        productResponse.setLastPage(true);
    }

    @Test
    void testAddProduct_Success() {
        // Arrange
        when(productService.addProduct(anyLong(), anyLong(), any(Product.class))).thenReturn(productDTO);

        // Act
        ResponseEntity<ProductDTO> response = productController.addProduct(1L, 1L, product);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test Product", response.getBody().getProductName());
        verify(productService).addProduct(1L, 1L, product);
    }

    @Test
    void testGetProductById_Success() {
        // Arrange
        when(productService.getProductById(1L)).thenReturn(productDTO);

        // Act
        ResponseEntity<ProductDTO> response = productController.getProductById(1L);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getProductId());
        assertEquals("Test Product", response.getBody().getProductName());
    }

    @Test
    void testGetAllProducts_ReturnsCorrectCount() {
        // Arrange
        when(productService.getAllProducts(anyInt(), anyInt(), anyString(), anyString(), any(), any()))
                .thenReturn(productResponse);

        // Act
        ResponseEntity<ProductResponse> response = productController.getAllProducts(0, 10, "productId", "desc", null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getContent().size());
        assertEquals(1L, response.getBody().getTotalElements());
    }

    @Test
    void testGetProductsByCategory_ReturnsCorrectCount() {
        // Arrange
        Page<ProductDTO> productPage = new PageImpl<>(Arrays.asList(productDTO));
        when(productService.getProductsByCategory(1L, 0, 8)).thenReturn(productPage);

        // Act
        ResponseEntity<Page<ProductDTO>> response = productController.getProductsByCategory(1L, 0, 8);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getContent().size());
    }
}
