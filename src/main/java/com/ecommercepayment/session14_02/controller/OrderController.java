package com.ecommercepayment.session14_02.controller;

import com.ecommercepayment.session14_02.entity.Product;
import com.ecommercepayment.session14_02.exception.BusinessException;
import com.ecommercepayment.session14_02.repository.ProductRepository;
import com.ecommercepayment.session14_02.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final ProductRepository productRepository;

    public OrderController(OrderService orderService, ProductRepository productRepository) {
        this.orderService = orderService;
        this.productRepository = productRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String ordersPage(Model model) {
        // Tạo map productId -> Product để hiển thị tên và tồn kho trong bảng đơn hàng.
        Map<Long, Product> productMap = productRepository.findAll()
                .stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("productMap", productMap);
        return "orders";
    }

    @PostMapping("/orders/cancel")
    public String cancelOrder(@RequestParam("orderId") Long orderId, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(orderId);
            redirectAttributes.addFlashAttribute("successMessage", "Hủy đơn thành công và đã hoàn kho.");
        } catch (BusinessException ex) {
            // Lỗi nghiệp vụ (vd: không tồn tại orderId) sẽ trả về thông báo rõ ràng cho người dùng.
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống khi hủy đơn.");
        }
        return "redirect:/orders";
    }
}


