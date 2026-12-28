package com.example.shop.adapters.persistence.ordering;

import org.springframework.data.jpa.repository.JpaRepository;

interface PaymentAttemptJpaRepository extends JpaRepository<PaymentAttemptJpaEntity, String> {}
