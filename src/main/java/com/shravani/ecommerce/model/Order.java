package com.shravani.ecommerce.model;

import com.shravani.ecommerce.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order extends BaseModel{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private BigDecimal totalAmount;

//    CascadeType.ALL saves order items along with the order.
    @OneToMany(mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    private Address deliveryAddress;

    @Column
    private String deliveryFullName;

    @Column
    private String deliveryPhoneNumber;

    @Column
    private String deliveryAddressLine;

    @Column
    private String deliveryCity;

    @Column
    private String deliveryState;

    @Column
    private String deliveryPincode;

    @Column
    private String deliveryCountry;
}
