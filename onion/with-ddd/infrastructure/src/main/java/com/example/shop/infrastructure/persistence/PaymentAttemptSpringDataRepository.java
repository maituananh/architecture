package com.example.shop.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface PaymentAttemptSpringDataRepository extends JpaRepository<PaymentAttemptJpaEntity, String> {}
