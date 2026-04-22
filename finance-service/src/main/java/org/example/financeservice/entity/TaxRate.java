package org.example.financeservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tax_rates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tax_name", nullable = false, unique = true, length = 100)
    private String taxName;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentage;

    @OneToMany(mappedBy = "taxRate")
    @Builder.Default
    private List<Invoice> invoices = new ArrayList<>();
}