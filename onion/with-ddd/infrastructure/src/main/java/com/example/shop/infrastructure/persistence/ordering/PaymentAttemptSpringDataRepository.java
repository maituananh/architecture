package com.example.shop.infrastructure.persistence.ordering;

import org.springframework.data.jpa.repository.JpaRepository;

interface PaymentAttemptSpringDataRepository extends JpaRepository<PaymentAttemptJpaEntity, String> {}
