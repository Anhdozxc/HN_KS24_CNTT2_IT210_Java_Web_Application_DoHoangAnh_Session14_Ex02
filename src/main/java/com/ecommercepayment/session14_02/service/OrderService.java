package com.ecommercepayment.session14_02.service;

import com.ecommercepayment.session14_02.entity.OrderEntity;
import com.ecommercepayment.session14_02.entity.Product;
import com.ecommercepayment.session14_02.exception.BusinessException;
import com.ecommercepayment.session14_02.repository.OrderRepository;
import com.ecommercepayment.session14_02.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public List<OrderEntity> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        // 1) Tìm đơn hàng, không có thì dừng ngay và báo lỗi thân thiện.
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Đơn hàng không tồn tại!"));

        // 2) Chặn hủy lặp để tránh cộng kho nhiều lần.
        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new BusinessException("Đơn hàng đã ở trạng thái CANCELLED.");
        }

        // 3) Kiểm tra dữ liệu đầu vào trước khi cập nhật DB.
        if (order.getProductId() == null) {
            throw new BusinessException("Đơn hàng không có productId, không thể hoàn kho.");
        }

        Product product = productRepository.findById(order.getProductId())
                .orElseThrow(() -> new BusinessException("Sản phẩm của đơn hàng không tồn tại."));

        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new BusinessException("Số lượng trong đơn hàng không hợp lệ.");
        }

        // Bước 1: Cập nhật trạng thái đơn hàng.
        order.setStatus("CANCELLED");
        orderRepository.save(order);

        // Bước 2: Hoàn lại số lượng vào kho.
        product.setStock(product.getStock() + order.getQuantity());
        productRepository.save(product);

        // Nếu có lỗi ở bất kỳ bước nào, @Transactional sẽ rollback toàn bộ.
    }
}


