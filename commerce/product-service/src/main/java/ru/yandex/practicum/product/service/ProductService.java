package ru.yandex.practicum.product.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;
import ru.yandex.practicum.product.entity.Category;
import ru.yandex.practicum.product.entity.Product;
import ru.yandex.practicum.product.repository.CategoryRepository;
import ru.yandex.practicum.product.repository.ProductRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<ProductDto> getAllActive() {
        return productRepository.findAllByActiveTrue()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public ProductDto getById(Long id) {
        return mapToDto(findProductOrThrow(id));
    }

    public List<ProductDto> getByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new EntityNotFoundException("Категория с ID " + categoryId + " не найдена");
        }
        return productRepository.findAllByCategoryIdAndActiveTrue(categoryId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public List<ProductDto> searchByName(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return productRepository.findAllByNameContainingIgnoreCaseAndActiveTrue(query.trim())
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    
    @Transactional
    public ProductDto create(CreateProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new EntityNotFoundException("Категория с ID " + request.categoryId() + " не найдена"));

        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .category(category)
                .imageUrl(request.imageUrl())
                .active(true)
                .build();

        return mapToDto(productRepository.save(product));
    }

    
    @Transactional
    public ProductDto update(Long id, UpdateProductRequest request) {
        Product product = findProductOrThrow(id);

        if (request.name() != null) {
            product.setName(request.name());
        }
        if (request.description() != null) {
            product.setDescription(request.description());
        }
        if (request.price() != null) {
            product.setPrice(request.price());
        }
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Категория с ID " + request.categoryId() + " не найдена"));
            product.setCategory(category);
        }
        if (request.imageUrl() != null) {
            product.setImageUrl(request.imageUrl());
        }
        if (request.active() != null) {
            product.setActive(request.active());
        }

        return mapToDto(productRepository.save(product));
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Товар с ID " + id + " не найден"));
    }

    private ProductDto mapToDto(Product product) {
        Category category = product.getCategory();
        CategoryDto categoryDto = new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription()
        );

        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                categoryDto,
                product.getImageUrl(),
                product.getActive()
        );
    }
}
