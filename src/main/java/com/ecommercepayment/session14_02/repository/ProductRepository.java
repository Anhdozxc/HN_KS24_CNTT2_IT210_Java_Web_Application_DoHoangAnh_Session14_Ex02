package com.ecommercepayment.session14_02.repository;

import com.ecommercepayment.session14_02.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}

