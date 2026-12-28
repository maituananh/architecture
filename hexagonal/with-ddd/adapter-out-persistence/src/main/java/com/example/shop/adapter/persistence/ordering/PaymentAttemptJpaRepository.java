package com.example.shop.adapter.persistence.ordering;

import org.springframework.data.jpa.repository.JpaRepository;

interface PaymentAttemptJpaRepository extends JpaRepository<PaymentAttemptJpaEntity, String> {}
