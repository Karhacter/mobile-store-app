package com.backend.backend_java.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.backend.backend_java.entity.Brand;
import com.backend.backend_java.entity.Category;
import com.backend.backend_java.entity.Product;
import com.backend.backend_java.exceptions.ResourceNotFoundException;
import com.backend.backend_java.payloads.ProductDTO;
import com.backend.backend_java.payloads.ProductResponse;
import com.backend.backend_java.repository.BrandRepo;
import com.backend.backend_java.repository.CategoryRepo;
import com.backend.backend_java.repository.ProductRepo;
import com.backend.backend_java.service.impl.ProductServiceImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepo productRepo;

    @Mock
    private CategoryRepo categoryRepo;

    @Mock
    private BrandRepo brandRepo;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;
    private ProductDTO productDTO;
    private Category category;
    private Brand brand;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setProductId(1L);
        product.setProductName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(100.0);
        product.setDiscount(10.0);
        product.setQuantity(50);

        productDTO = new ProductDTO();
        productDTO.setProductId(1L);
        productDTO.setProductName("Test Product");

        category = new Category();
        category.setCategoryId(1L);
        category.setCategoryName("Test Category");
        category.setProducts(new ArrayList<>()); // Initialize products list
        category.setCategoryQty(0L);

        brand = new Brand();
        brand.setBrandId(1L);
        brand.setBrandName("Test Brand");
        brand.setBrandQty(0L);
    }

    @Test
    void testAddProduct_Success() {
        // Arrange
        when(categoryRepo.findById(1L)).thenReturn(Optional.of(category));
        when(brandRepo.findById(1L)).thenReturn(Optional.of(brand));
        when(productRepo.findMaxProductId()).thenReturn(0L);
        when(productRepo.save(any(Product.class))).thenReturn(product);
        when(modelMapper.map(product, ProductDTO.class)).thenReturn(productDTO);

        // Act
        ProductDTO result = productService.addProduct(1L, 1L, product);

        // Assert
        assertNotNull(result);
        assertEquals("Test Product", result.getProductName());
        verify(productRepo).save(any(Product.class));
        verify(categoryRepo).save(category);
        verify(brandRepo).save(brand);
    }

    @Test
    void testGetProductById_Success() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(modelMapper.map(product, ProductDTO.class)).thenReturn(productDTO);

        // Act
        ProductDTO result = productService.getProductById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getProductId());
    }

    @Test
    void testGetProductById_NotFound() {
        // Arrange
        when(productRepo.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(1L));
    }

    @Test
    void testGetAllProducts_ReturnsCorrectCount() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10, Sort.by("productId").descending());
        List<Product> products = Arrays.asList(product, new Product());
        Page<Product> productPage = new PageImpl<>(products, pageable, 2);

        when(productRepo.findAll(pageable)).thenReturn(productPage);
        when(modelMapper.map(any(Product.class), eq(ProductDTO.class))).thenReturn(productDTO);

        // Act
        ProductResponse result = productService.getAllProducts(0, 10, "productId", "desc", null, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(2, result.getTotalElements());
    }
}
