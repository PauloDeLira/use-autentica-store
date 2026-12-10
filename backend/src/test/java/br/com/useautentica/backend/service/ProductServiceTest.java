package br.com.useautentica.backend.service;

import br.com.useautentica.backend.dto.product.ProductRequest;
import br.com.useautentica.backend.dto.product.ProductResponse;
import br.com.useautentica.backend.entity.Category;
import br.com.useautentica.backend.entity.Product;
import br.com.useautentica.backend.entity.ProductImage;
import br.com.useautentica.backend.exception.BusinessException;
import br.com.useautentica.backend.exception.ResourceNotFoundException;
import br.com.useautentica.backend.repository.ProductImageRepository;
import br.com.useautentica.backend.repository.ProductRepository;
import br.com.useautentica.backend.repository.ProductVariantRepository;
import br.com.useautentica.backend.storage.ImageStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryService categoryService;

    @Mock
    private ProductImageRepository productImageRepository;

    @Mock
    private ProductVariantRepository productVariantRepository;

    @Mock
    private ImageStorageService imageStorageService;

    @InjectMocks
    private ProductService productService;

    @Test
    void createsProductWhenCategoryIsActive() {
        UUID categoryId = UUID.randomUUID();
        Category category = new Category("Camisetas", null);
        when(categoryService.findActiveByIdOrThrow(categoryId)).thenReturn(category);
        when(productRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.create(
                new ProductRequest("Camiseta Oversized", null, new BigDecimal("89.90"), categoryId));

        assertThat(response.name()).isEqualTo("Camiseta Oversized");
        assertThat(response.active()).isTrue();
    }

    @Test
    void rejectsCreateWhenCategoryIsInactive() {
        UUID categoryId = UUID.randomUUID();
        when(categoryService.findActiveByIdOrThrow(categoryId))
                .thenThrow(new BusinessException("CATEGORY_INACTIVE", "A categoria informada está inativa"));

        assertThatThrownBy(() -> productService.create(
                new ProductRequest("Camiseta Oversized", null, new BigDecimal("89.90"), categoryId)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void hidesInactiveProductFromCatalog() {
        UUID id = UUID.randomUUID();
        Product product = new Product("Camiseta", null, new BigDecimal("50.00"), new Category("Camisetas", null));
        product.setActive(false);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.findActiveByIdForCatalog(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deletesProductWithItsVariantsAndImages() {
        UUID id = UUID.randomUUID();
        Product product = new Product("Camiseta", null, new BigDecimal("50.00"), new Category("Camisetas", null));
        ProductImage image = new ProductImage(product, "chave-storage", "https://cdn/foto.jpg", null, 0);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productImageRepository.findByProductIdOrderByDisplayOrderAsc(id)).thenReturn(List.of(image));

        productService.delete(id);

        verify(productImageRepository).deleteAll(List.of(image));
        verify(productVariantRepository).deleteByProductId(id);
        verify(productRepository).delete(product);
        verify(imageStorageService).delete("chave-storage");
    }

    @Test
    void deletesProductEvenWhenStorageRemovalFails() {
        UUID id = UUID.randomUUID();
        Product product = new Product("Camiseta", null, new BigDecimal("50.00"), new Category("Camisetas", null));
        ProductImage image = new ProductImage(product, "chave-storage", "https://cdn/foto.jpg", null, 0);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productImageRepository.findByProductIdOrderByDisplayOrderAsc(id)).thenReturn(List.of(image));
        doThrow(new IllegalStateException("Cloudinary fora do ar")).when(imageStorageService).delete("chave-storage");

        productService.delete(id);

        verify(productRepository).delete(product);
    }

    @Test
    void showsInactiveProductForAdmin() {
        UUID id = UUID.randomUUID();
        Product product = new Product("Camiseta", null, new BigDecimal("50.00"), new Category("Camisetas", null));
        product.setActive(false);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productImageRepository.findByProductIdOrderByDisplayOrderAsc(any())).thenReturn(List.of());

        ProductResponse response = productService.findByIdForAdmin(id);

        assertThat(response.active()).isFalse();
    }

    @Test
    void includesInactiveProductsInAdminListing() {
        Product active = new Product("Camiseta", null, new BigDecimal("50.00"), new Category("Camisetas", null));
        Product inactive = new Product("Vestido", null, new BigDecimal("80.00"), new Category("Vestidos", null));
        inactive.setActive(false);
        when(productRepository.findAll()).thenReturn(List.of(active, inactive));
        when(productImageRepository.findByProductIdInOrderByDisplayOrderAsc(any())).thenReturn(List.of());
        when(productVariantRepository.findByProductIdInAndActiveTrue(any())).thenReturn(List.of());

        var summaries = productService.findAllForAdmin();

        assertThat(summaries).hasSize(2);
        assertThat(summaries).anySatisfy(summary -> assertThat(summary.active()).isFalse());
    }
}
