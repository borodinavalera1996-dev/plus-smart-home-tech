package ru.yandex.practicum.inventory.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "inventory",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_inventory_product_id", columnNames = "product_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false, updatable = false)
    private Long productId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Inventory(Long productId, Integer quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("productId не может быть null");
        }
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Количество товара не может быть отрицательным или null");
        }
        this.productId = productId;
        this.quantity = quantity;
        this.reservedQuantity = 0;
    }

    @Transient
    public Integer getAvailableQuantity() {
        int total = this.quantity != null ? this.quantity : 0;
        int reserved = this.reservedQuantity != null ? this.reservedQuantity : 0;
        return total - reserved;
    }

    public void reserve(int amount) {
        validatePositiveAmount(amount);
        if (getAvailableQuantity() < amount) {
            throw new IllegalStateException("Недостаточно доступного товара для резерва");
        }
        this.reservedQuantity += amount;
    }

    public void release(int amount) {
        validatePositiveAmount(amount);
        if (this.reservedQuantity < amount) {
            throw new IllegalStateException("Нельзя снять с резерва больше, чем зарезервировано");
        }
        this.reservedQuantity -= amount;
    }

    public void commit(int amount) {
        validatePositiveAmount(amount);
        if (this.reservedQuantity < amount) {
            throw new IllegalStateException("Нельзя списать больше, чем зарезервировано");
        }
        this.reservedQuantity -= amount;
        this.quantity -= amount;
    }

    public void restock(int amount) {
        validatePositiveAmount(amount);
        this.quantity += amount;
    }

    private void validatePositiveAmount(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }
    }
}
