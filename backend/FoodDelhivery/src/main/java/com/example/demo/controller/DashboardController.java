package com.example.demo.controller;

import com.example.demo.entity.Order;
import com.example.demo.entity.Restaurant;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<Map<String, Object>> getRestaurantStats(@PathVariable Long restaurantId) {
        List<Order> orders = orderRepository.findByRestaurantIdOrderByOrderTimeDesc(restaurantId);
        
        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orders.size());
        stats.put("totalRevenue", totalRevenue);
        stats.put("recentOrders", orders.stream().limit(5).toList());

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        List<Order> orders = orderRepository.findAll();
        
        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orders.size());
        stats.put("totalRevenue", totalRevenue);
        // Sort by ID desc to show newest first
        List<Order> recentOrders = orders.stream()
                .sorted((o1, o2) -> o2.getId().compareTo(o1.getId()))
                .limit(10)
                .toList();
        stats.put("recentOrders", recentOrders);

        return ResponseEntity.ok(stats);
    }
}
