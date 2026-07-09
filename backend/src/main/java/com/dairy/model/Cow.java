package com.dairy.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cows")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cow_id")
    private Long id;

    @Column(name = "tag_number", unique = true, nullable = false, length = 50)
    private String tagNumber;

    @Column(nullable = false, length = 100)
    private String breed;

    @Column(name = "dob", nullable = false)
    private LocalDate dateOfBirth;

    @Column(precision = 6, scale = 2)
    private BigDecimal weight;

    @Column(name = "purchase_price", precision = 10, scale = 2)
    private BigDecimal purchasePrice;

    @Column(name = "health_status", length = 255)
    private String healthStatus;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, SOLD, DECEASED
}
