package com.wheres.api.product.infrastructure.rest;

import com.wheres.api.product.application.dto.*;
import com.wheres.api.product.application.dto.ProductListingFilter;
import com.wheres.api.product.application.usecase.*;
import com.wheres.api.product.application.usecase.IncrementProductViewUseCase;
import com.wheres.api.product.infrastructure.presenter.ProductPresenter;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductBySlugUseCase getProductBySlugUseCase;
    private final GetProductsByOwnerUseCase getProductsByOwnerUseCase;
    private final SearchProductsUseCase searchProductsUseCase;
    private final GetMyProductsUseCase getMyProductsUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final ChangeProductStatusUseCase changeProductStatusUseCase;
    private final UploadProductPhotoUseCase uploadProductPhotoUseCase;
    private final ReorderProductPhotosUseCase reorderProductPhotosUseCase;
    private final RemoveProductPhotoUseCase removeProductPhotoUseCase;
    private final IncrementProductViewUseCase incrementProductViewUseCase;
    private final ProductPresenter productPresenter;

    public ProductController(
            CreateProductUseCase createProductUseCase,
            GetProductBySlugUseCase getProductBySlugUseCase,
            GetProductsByOwnerUseCase getProductsByOwnerUseCase,
            SearchProductsUseCase searchProductsUseCase,
            GetMyProductsUseCase getMyProductsUseCase,
            UpdateProductUseCase updateProductUseCase,
            DeleteProductUseCase deleteProductUseCase,
            ChangeProductStatusUseCase changeProductStatusUseCase,
            UploadProductPhotoUseCase uploadProductPhotoUseCase,
            ReorderProductPhotosUseCase reorderProductPhotosUseCase,
            RemoveProductPhotoUseCase removeProductPhotoUseCase,
            IncrementProductViewUseCase incrementProductViewUseCase,
            ProductPresenter productPresenter) {
        this.createProductUseCase = createProductUseCase;
        this.getProductBySlugUseCase = getProductBySlugUseCase;
        this.getProductsByOwnerUseCase = getProductsByOwnerUseCase;
        this.searchProductsUseCase = searchProductsUseCase;
        this.getMyProductsUseCase = getMyProductsUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
        this.changeProductStatusUseCase = changeProductStatusUseCase;
        this.uploadProductPhotoUseCase = uploadProductPhotoUseCase;
        this.reorderProductPhotosUseCase = reorderProductPhotosUseCase;
        this.removeProductPhotoUseCase = removeProductPhotoUseCase;
        this.incrementProductViewUseCase = incrementProductViewUseCase;
        this.productPresenter = productPresenter;
    }

    @GetMapping("/public/products/{slug}")
    public ResponseEntity<ProductResponseDTO> getBySlug(@PathVariable String slug) {
        var product = getProductBySlugUseCase.execute(slug);
        return ResponseEntity.ok(productPresenter.toResponseDTO(product));
    }

    @PostMapping("/public/products/{slug}/view")
    public ResponseEntity<Void> incrementView(@PathVariable String slug) {
        incrementProductViewUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/public/products")
    public ResponseEntity<Page<ProductSummaryDTO>> getProducts(
            @RequestParam(required = false) String ownerAlias,
            @RequestParam(required = false) String q,
            @RequestParam(name = "categoryId", required = false) String categoryId,
            @RequestParam(name = "priceMin", required = false) java.math.BigDecimal priceMin,
            @RequestParam(name = "priceMax", required = false) java.math.BigDecimal priceMax,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "sort", defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (ownerAlias != null && !ownerAlias.isBlank()) {
            var filter = new ProductListingFilter();
            filter.setQ(q);
            filter.setCategoryId(categoryId);
            filter.setPriceMin(priceMin);
            filter.setPriceMax(priceMax);
            filter.setStatus(status);
            filter.setSort(sort);

            var products = getProductsByOwnerUseCase.execute(ownerAlias, page, size, filter);
            return ResponseEntity.ok(productPresenter.toSummaryPage(products));
        }
        var products = searchProductsUseCase.execute(q, page, size);
        return ResponseEntity.ok(productPresenter.toSummaryPage(products));
    }

    @GetMapping("/auth/products/mine")
    public ResponseEntity<Page<ProductResponseDTO>> getMyProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var products = getMyProductsUseCase.execute(page, size);
        return ResponseEntity.ok(productPresenter.toResponsePage(products));
    }

    @PostMapping("/auth/products")
    public ResponseEntity<ProductResponseDTO> create(@RequestBody @Valid CreateProductRequestDTO dto) {
        var product = createProductUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(productPresenter.toResponseDTO(product));
    }

    @PutMapping("/auth/products/{slug}")
    public ResponseEntity<ProductResponseDTO> update(
            @PathVariable String slug,
            @RequestBody UpdateProductRequestDTO dto) {
        var product = updateProductUseCase.execute(slug, dto);
        return ResponseEntity.ok(productPresenter.toResponseDTO(product));
    }

    @PostMapping("/auth/products/{slug}/photos")
    public ResponseEntity<ProductResponseDTO> uploadPhoto(
            @PathVariable String slug,
            @RequestParam("file") MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(file.getInputStream(), file.getOriginalFilename(), file.getContentType());
        var product = uploadProductPhotoUseCase.execute(slug, fileInput);
        return ResponseEntity.ok(productPresenter.toResponseDTO(product));
    }

    @PatchMapping("/auth/products/{slug}/photos/reorder")
    public ResponseEntity<ProductResponseDTO> reorderPhotos(
            @PathVariable String slug,
            @RequestBody ReorderProductPhotosRequestDTO dto) {
        var product = reorderProductPhotosUseCase.execute(slug, dto.order());
        return ResponseEntity.ok(productPresenter.toResponseDTO(product));
    }

    @DeleteMapping("/auth/products/{slug}/photos/{index}")
    public ResponseEntity<ProductResponseDTO> removePhoto(
            @PathVariable String slug,
            @PathVariable int index) {
        var product = removeProductPhotoUseCase.execute(slug, index);
        return ResponseEntity.ok(productPresenter.toResponseDTO(product));
    }

    @DeleteMapping("/auth/products/{slug}")
    public ResponseEntity<Void> delete(@PathVariable String slug) {
        deleteProductUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/auth/products/{slug}/status")
    public ResponseEntity<ProductResponseDTO> changeStatus(
            @PathVariable String slug,
            @RequestBody @Valid ChangeProductStatusRequestDTO dto) {
        var product = changeProductStatusUseCase.execute(slug, dto);
        return ResponseEntity.ok(productPresenter.toResponseDTO(product));
    }
}
