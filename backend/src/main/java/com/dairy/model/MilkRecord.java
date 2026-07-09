package com.dairy.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "milk_records", uniqueConstraints = {@UniqueConstraint(columnNames = {"cow_id", "date"})})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MilkRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Long recordId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cow_id", nullable = false)
    private Cow cow;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "morning_milk", nullable = false, precision = 5, scale = 2)
    private BigDecimal morningMilk;

    @Column(name = "evening_milk", nullable = false, precision = 5, scale = 2)
    private BigDecimal eveningMilk;

    @Column(name = "total_milk", precision = 5, scale = 2, insertable = false, updatable = false)
    private BigDecimal totalMilk;
}
