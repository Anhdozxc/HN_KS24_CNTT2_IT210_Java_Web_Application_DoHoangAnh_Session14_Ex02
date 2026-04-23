package com.ecommercepayment.session14_02.repository;

import com.ecommercepayment.session14_02.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
}

