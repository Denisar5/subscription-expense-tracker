package com.denis.subtracker.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.BitSet;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",  nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    @Column(name = "name", length = 150, nullable = false)
    private String name;
    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle",  nullable = false, length = 20)
    private BillingCycle billingCycle;
    @Column(name = "next_billing_date", nullable = false)
    private LocalDate nextBillingDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20,  nullable = false)
    private SubscriptionStatus status;

    public Subscription(User user, Category category, String name, BigDecimal amount, BillingCycle billingCycle,  LocalDate nextBillingDate) {
        this.user = user;
        this.category = category;
        this.name = name;
        this.amount = amount;
        this.billingCycle = billingCycle;
        this.nextBillingDate = nextBillingDate;
        this.status = SubscriptionStatus.ACTIVE;
    }

}
