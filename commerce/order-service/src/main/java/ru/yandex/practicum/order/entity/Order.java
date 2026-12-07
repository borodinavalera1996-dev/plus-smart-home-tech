package ru.yandex.practicum.order.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @Column(name = "total_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "status_details")
    private String statusDetails;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public Order(String customerName, String customerEmail, List<OrderItem> items) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Имя покупателя обязательно");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("Email обязателен");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Заказ должен содержать хотя бы один товар");
        }
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.status = OrderStatus.CREATED;
        this.statusDetails = "Заказ создан";
        this.createdAt = LocalDateTime.now();

        items.forEach(this::addItem);
        recalculateTotalPrice();
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    private void addItem(OrderItem item) {
        item.setOrder(this);
        this.items.add(item);
    }

    private void recalculateTotalPrice() {
        this.totalPrice = this.items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
