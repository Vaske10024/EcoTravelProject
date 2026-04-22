package org.example.bookingservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cancellation_policies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancellationPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_name", nullable = false, unique = true, length = 150)
    private String policyName;

    @Column(name = "refund_percentage", nullable = false)
    private Integer refundPercentage;

    @OneToMany(mappedBy = "cancellationPolicy")
    @Builder.Default
    private List<Booking> bookings = new ArrayList<>();
}
