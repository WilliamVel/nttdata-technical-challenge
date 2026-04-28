package com.nttdata.banking.ledger.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customer_cache")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false, unique = true)
    private Long customerId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 20)
    private String identification;
}
