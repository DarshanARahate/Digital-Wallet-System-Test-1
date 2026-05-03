package com.digitalwallet.transaction.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fromWalletId;
    private String toWalletId;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column(unique = true, nullable = false, updatable = false)
    private String referenceId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        if (referenceId == null) {
            referenceId = UUID.randomUUID().toString();
        }

        createdAt = LocalDateTime.now();
    }
}



//public class Transaction {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String fromWalletId;
//    private String toWalletId;
//    private String type;
//    private BigDecimal amount;
//    private String status;
//    private String referenceId;
//    private LocalDateTime createdAt;
//
//    @PrePersist
//    public void prePersist() {
//        referenceId = UUID.randomUUID().toString();
//        createdAt = LocalDateTime.now();
//        status = "SUCCESS";
//    }
//}