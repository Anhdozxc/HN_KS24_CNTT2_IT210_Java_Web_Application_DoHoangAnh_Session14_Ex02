package com.ecommercepayment.session14_02.config;

import com.ecommercepayment.session14_02.entity.OrderEntity;
import com.ecommercepayment.session14_02.entity.Product;
import com.ecommercepayment.session14_02.repository.OrderRepository;
import com.ecommercepayment.session14_02.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(ProductRepository productRepository, OrderRepository orderRepository) {
        return args -> {
            // Chỉ tạo dữ liệu mẫu khi DB đang trống để tránh thêm lặp.
            if (productRepository.count() == 0) {
                Product p1 = new Product();
                p1.setName("Tai nghe Bluetooth");
                p1.setStock(20);
                productRepository.save(p1);

                Product p2 = new Product();
                p2.setName("Bàn phím cơ");
                p2.setStock(15);
                productRepository.save(p2);
            }

            if (orderRepository.count() == 0) {
                Product firstProduct = productRepository.findAll().getFirst();
                Product secondProduct = productRepository.findAll().getLast();

                OrderEntity o1 = new OrderEntity();
                o1.setProductId(firstProduct.getId());
                o1.setQuantity(2);
                o1.setStatus("PENDING");
                orderRepository.save(o1);

                OrderEntity o2 = new OrderEntity();
                o2.setProductId(secondProduct.getId());
                o2.setQuantity(1);
                o2.setStatus("PENDING");
                orderRepository.save(o2);
            }
        };
    }
}

