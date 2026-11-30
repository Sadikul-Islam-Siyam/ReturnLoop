package com.returnloop.inspection.entity;

import com.returnloop.borrow.entity.BorrowTransaction;
import com.returnloop.container.entity.Container;
import com.returnloop.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inspection_logs")
@Getter
@Setter
@NoArgsConstructor
public class InspectionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrow_id", nullable = false, unique = true)
    private BorrowTransaction borrow;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "container_id", nullable = false)
    private Container container;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspector_id", nullable = false)
    private User inspector;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ConditionStatus conditionStatus;

    @Column(nullable = false)
    private boolean cleaningRequired;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal damageFee;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime inspectedAt;
}
