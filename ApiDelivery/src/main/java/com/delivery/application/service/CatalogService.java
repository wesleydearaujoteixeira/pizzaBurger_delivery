package com.delivery.application.service;

import com.delivery.application.dto.PageResponse;
import com.delivery.application.dto.catalog.CategoryRequest;
import com.delivery.application.dto.catalog.CategoryResponse;
import com.delivery.application.dto.catalog.ProductRequest;
import com.delivery.application.dto.catalog.ProductResponse;
import com.delivery.application.mapper.CatalogMapper;
import com.delivery.common.exception.BusinessException;
import com.delivery.common.exception.ResourceNotFoundException;
import com.delivery.domain.entity.Category;
import com.delivery.domain.entity.Product;
import com.delivery.domain.entity.ProductImage;
import com.delivery.domain.repository.CategoryRepository;
import com.delivery.domain.repository.ProductImageRepository;
import com.delivery.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private static final Set<String> ALLOWED_IMAGE_TYPES =
            Set.of(MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, "image/webp");

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final CatalogMapper mapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> listActiveCategories() {
        return categoryRepository.findByActiveTrueAndDeletedAtIsNullOrderByDisplayOrder()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> listProducts(String categorySlug, Pageable pageable) {
        Page<Product> page = (categorySlug == null)
                ? productRepository.findByActiveTrueAndDeletedAtIsNull(pageable)
                : productRepository.findByCategorySlugAndActiveTrueAndDeletedAtIsNull(categorySlug, pageable);
        return PageResponse.of(page.map(mapper::toResponse));
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.name().trim();
        String slug = (request.slug() == null || request.slug().isBlank())
                ? slugify(name)
                : request.slug();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Ja existe uma categoria com esse nome", HttpStatus.CONFLICT);
        }
        if (categoryRepository.existsBySlug(slug)) {
            throw new BusinessException("Ja existe uma categoria com esse slug", HttpStatus.CONFLICT);
        }
        Category category = Category.builder()
                .name(name)
                .slug(slug)
                .iconName(request.iconName())
                .displayOrder(request.displayOrder() == null ? 0 : request.displayOrder())
                .active(true)
                .build();
        return mapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request, MultipartFile image) {
        Category category = categoryRepository.findByUuidAndDeletedAtIsNull(request.categoryUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria"));
        Product product = productRepository.save(Product.builder()
                .category(category)
                .name(request.name().trim())
                .description(request.description().trim())
                .type(request.type())
                .basePrice(request.basePrice())
                .active(true)
                .build());
        if (image != null && !image.isEmpty()) {
            product.setImageUrl(saveImage(product, image));
        }
        return mapper.toResponse(product);
    }

    @Transactional
    public void deleteProduct(UUID uuid) {
        Product product = productRepository.findByUuidAndDeletedAtIsNull(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Produto"));
        // Soft delete: pedidos antigos continuam referenciando o produto
        product.softDelete();
    }

    @Transactional(readOnly = true)
    public ProductImageData getProductImage(UUID productUuid) {
        return productImageRepository.findByProductUuidAndDeletedAtIsNull(productUuid)
                .map(img -> new ProductImageData(img.getContentType(), img.getData()))
                .orElseThrow(() -> new ResourceNotFoundException("Imagem do produto"));
    }

    public record ProductImageData(String contentType, byte[] data) {}

    private String saveImage(Product product, MultipartFile image) {
        String contentType = image.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException("Formato de imagem invalido. Use JPEG, PNG ou WebP",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        byte[] data;
        try {
            data = image.getBytes();
        } catch (IOException e) {
            throw new BusinessException("Falha ao ler a imagem enviada", HttpStatus.BAD_REQUEST);
        }
        productImageRepository.save(ProductImage.builder()
                .product(product)
                .contentType(contentType)
                .data(data)
                .build());
        return "/api/v1/products/" + product.getUuid() + "/image";
    }

    /** Gera slug a partir do nome: remove acentos e troca separadores por hifen. */
    private static String slugify(String name) {
        String slug = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
        if (slug.isBlank()) {
            throw new BusinessException("Nao foi possivel gerar um slug a partir do nome; informe o campo slug",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
        return slug;
    }
}
