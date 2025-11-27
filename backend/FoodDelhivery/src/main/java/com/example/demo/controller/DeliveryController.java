package com.example.demo.controller;

import com.example.demo.entity.Delivery;
import com.example.demo.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    @GetMapping("/available")
    public List<com.example.demo.entity.Order> getAvailableOrders() {
        return deliveryService.getAvailableOrders();
    }

    @PostMapping("/assign/{orderId}")
    public ResponseEntity<?> assignDelivery(@PathVariable Long orderId) {
        // In a real app, this might be auto-assigned or picked by an agent
        // For demo, the current user (agent) claims the order
        try {
            return ResponseEntity.ok(deliveryService.assignDelivery(orderId, getCurrentUserEmail()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/order/{orderId}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long orderId) {
        try {
            deliveryService.deleteOrder(orderId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Delivery> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            return ResponseEntity.ok(deliveryService.updateStatus(id, status));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/my-deliveries")
    public List<Delivery> getMyDeliveries() {
        return deliveryService.getDeliveriesByAgent(getCurrentUserEmail());
    }
}
