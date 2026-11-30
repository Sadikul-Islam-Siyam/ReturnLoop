package com.returnloop.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "container_types")
@Getter
@Setter
@NoArgsConstructor
public class ContainerType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String typeName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContainerMaterial material;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseDeposit;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyLateFee;

    @Column(nullable = false)
    private int maxBorrowDays;
}
