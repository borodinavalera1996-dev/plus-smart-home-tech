package ru.yandex.practicum.inventory.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.inventory.dto.InventoryDto;
import ru.yandex.practicum.inventory.dto.ReserveRequest;
import ru.yandex.practicum.inventory.dto.ReserveResponse;
import ru.yandex.practicum.inventory.dto.UpdateInventoryRequest;
import ru.yandex.practicum.inventory.entity.Inventory;
import ru.yandex.practicum.inventory.exception.InsufficientStockException;
import ru.yandex.practicum.inventory.exception.NotFoundException;
import ru.yandex.practicum.inventory.repository.InventoryRepository;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<InventoryDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventoryDto getByProductId(Long productId) {
        return toDto(findInventoryByProductId(productId));
    }

    @Transactional
    public InventoryDto create(UpdateInventoryRequest request) {
        if (repository.existsByProductId(request.productId())) {
            throw new IllegalArgumentException(
                    "Складская запись для товара с productId=%d уже существует".formatted(request.productId())
            );
        }
        Inventory inventory = new Inventory(request.productId(), request.quantity());
        return toDto(repository.save(inventory));
    }

    @Transactional
    public InventoryDto updateQuantity(UpdateInventoryRequest request) {
        Inventory inventory = findInventoryByProductId(request.productId());
        inventory.setQuantity(request.quantity());
        return toDto(repository.save(inventory));
    }

    @Transactional
    public ReserveResponse reserve(ReserveRequest request) {
        Inventory inventory = findInventoryByProductId(request.productId());

        if (inventory.getAvailableQuantity() < request.quantity()) {
            throw new InsufficientStockException(
                    "Недостаточно товара для productId=%d. Доступно: %d, запрошено: %d"
                            .formatted(request.productId(), inventory.getAvailableQuantity(), request.quantity())
            );
        }

        inventory.reserve(request.quantity());
        Inventory saved = repository.save(inventory);

        return new ReserveResponse(
                true,
                saved.getAvailableQuantity(),
                "Товар успешно зарезервирован"
        );
    }

    private Inventory findInventoryByProductId(Long productId) {
        return repository.findByProductId(productId)
                .orElseThrow(() -> new NotFoundException(
                        "Складская запись для товара с productId=%d не найдена".formatted(productId)
                ));
    }

    private InventoryDto toDto(Inventory entity) {
        return new InventoryDto(
                entity.getId(),
                entity.getProductId(),
                entity.getQuantity(),
                entity.getReservedQuantity(),
                entity.getAvailableQuantity()
        );
    }
}
