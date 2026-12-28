package com.example.shop.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface PaymentAttemptJpaRepository extends JpaRepository<PaymentAttemptJpaEntity, String> {}
