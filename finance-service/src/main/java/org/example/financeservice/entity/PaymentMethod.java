package org.example.financeservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "payment_methods")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "method_name", nullable = false, unique = true, length = 80)
    private String methodName;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "paymentMethod")
    @Builder.Default
    private List<Transaction> transactions = new ArrayList<>();
}