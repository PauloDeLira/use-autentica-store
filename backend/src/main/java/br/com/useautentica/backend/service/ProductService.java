package br.com.useautentica.backend.service;

import br.com.useautentica.backend.dto.category.CategoryResponse;
import br.com.useautentica.backend.dto.product.ProductRequest;
import br.com.useautentica.backend.dto.product.ProductResponse;
import br.com.useautentica.backend.dto.product.ProductSummaryResponse;
import br.com.useautentica.backend.dto.productimage.ProductImageResponse;
import br.com.useautentica.backend.entity.Category;
import br.com.useautentica.backend.entity.Product;
import br.com.useautentica.backend.entity.ProductImage;
import br.com.useautentica.backend.entity.ProductVariant;
import br.com.useautentica.backend.exception.ResourceNotFoundException;
import br.com.useautentica.backend.repository.ProductImageRepository;
import br.com.useautentica.backend.repository.ProductRepository;
import br.com.useautentica.backend.repository.ProductVariantRepository;
import br.com.useautentica.backend.storage.ImageStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ProductImageRepository productImageRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ImageStorageService imageStorageService;

    public ProductService(
            ProductRepository productRepository,
            CategoryService categoryService,
            ProductImageRepository productImageRepository,
            ProductVariantRepository productVariantRepository,
            ImageStorageService imageStorageService
    ) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.productImageRepository = productImageRepository;
        this.productVariantRepository = productVariantRepository;
        this.imageStorageService = imageStorageService;
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> findActiveForCatalog(UUID categoryId, UUID sizeId, UUID colorId) {
        return toSummaries(productRepository.findActiveForCatalog(categoryId, sizeId, colorId));
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> findAllForAdmin() {
        return toSummaries(productRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ProductResponse findActiveByIdForCatalog(UUID id) {
        Product product = findByIdOrThrow(id);
        if (!product.isActive()) {
            throw new ResourceNotFoundException("PRODUCT_NOT_FOUND", "Produto não encontrado");
        }
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse findByIdForAdmin(UUID id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = categoryService.findActiveByIdOrThrow(request.categoryId());
        Product product = new Product(request.name(), request.description(), request.price(), category);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(UUID id, ProductRequest request) {
        Product product = findByIdOrThrow(id);
        Category category = categoryService.findActiveByIdOrThrow(request.categoryId());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(category);
        return toResponse(product);
    }

    @Transactional
    public ProductResponse setActive(UUID id, boolean active) {
        Product product = findByIdOrThrow(id);
        product.setActive(active);
        return toResponse(product);
    }

    @Transactional
    public void delete(UUID id) {
        Product product = findByIdOrThrow(id);
        List<ProductImage> images = productImageRepository.findByProductIdOrderByDisplayOrderAsc(id);

        productImageRepository.deleteAll(images);
        productVariantRepository.deleteByProductId(id);
        productRepository.delete(product);
        productRepository.flush();

        // Só depois do commit: o flush não garante nada, uma falha no commit devolveria
        // as linhas ao banco com os arquivos já apagados do Cloudinary.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    removeFromStorage(images);
                }
            });
        } else {
            removeFromStorage(images);
        }
    }

    // Falha no storage não desfaz a exclusão: sobra arquivo órfão, que custa espaço,
    // em vez de produto fantasma no catálogo.
    private void removeFromStorage(List<ProductImage> images) {
        for (ProductImage image : images) {
            try {
                imageStorageService.delete(image.getStorageKey());
            } catch (RuntimeException e) {
                log.warn("Falha ao remover a imagem {} do storage", image.getStorageKey(), e);
            }
        }
    }

    public Product findByIdOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PRODUCT_NOT_FOUND", "Produto não encontrado"));
    }

    private ProductResponse toResponse(Product product) {
        Category category = product.getCategory();
        CategoryResponse categoryResponse = new CategoryResponse(
                category.getId(), category.getName(), category.getDescription(), category.isActive());
        List<ProductImageResponse> images = productImageRepository.findByProductIdOrderByDisplayOrderAsc(product.getId()).stream()
                .map(this::toImageResponse)
                .toList();
        return new ProductResponse(
                product.getId(), product.getName(), product.getDescription(), product.getPrice(),
                product.isActive(), categoryResponse, images, product.getCreatedAt(), product.getUpdatedAt());
    }

    private ProductImageResponse toImageResponse(ProductImage image) {
        return new ProductImageResponse(image.getId(), image.getUrl(), image.getAltText(), image.getDisplayOrder());
    }

    private ProductSummaryResponse toSummary(Product product, String coverImageUrl, boolean available) {
        return new ProductSummaryResponse(
                product.getId(), product.getName(), product.getPrice(), product.isActive(),
                product.getCategory().getName(), coverImageUrl, available);
    }

    private List<ProductSummaryResponse> toSummaries(List<Product> products) {
        if (products.isEmpty()) {
            return List.of();
        }

        List<UUID> productIds = products.stream().map(Product::getId).toList();

        Map<UUID, String> coverImageByProductId = productImageRepository
                .findByProductIdInOrderByDisplayOrderAsc(productIds).stream()
                .collect(Collectors.toMap(
                        image -> image.getProduct().getId(),
                        ProductImage::getUrl,
                        (first, second) -> first));

        Map<UUID, Boolean> availabilityByProductId = productVariantRepository
                .findByProductIdInAndActiveTrue(productIds).stream()
                .collect(Collectors.groupingBy(
                        variant -> variant.getProduct().getId(),
                        Collectors.reducing(false, ProductVariant::isAvailable, Boolean::logicalOr)));

        return products.stream()
                .map(product -> toSummary(
                        product,
                        coverImageByProductId.get(product.getId()),
                        availabilityByProductId.getOrDefault(product.getId(), false)))
                .toList();
    }
}
