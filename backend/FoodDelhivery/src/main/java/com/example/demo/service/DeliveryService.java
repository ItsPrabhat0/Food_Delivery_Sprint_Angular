package com.example.demo.service;

import com.example.demo.entity.Delivery;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.User;
import com.example.demo.repository.DeliveryRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Delivery assignDelivery(Long orderId, String agentEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // Check if already assigned
        if (deliveryRepository.findByOrderId(orderId).isPresent()) {
            throw new RuntimeException("Order is already assigned to a delivery agent.");
        }
        
        User agent = userRepository.findByEmail(agentEmail)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        if (agent.getRole() != com.example.demo.entity.Role.DELIVERY_AGENT) {
            throw new RuntimeException("User is not a delivery agent");
        }

        Delivery delivery = new Delivery();
        delivery.setOrder(order);
        delivery.setDeliveryAgent(agent);
        delivery.setStatus("ASSIGNED"); 
        
        // Update order status to CONFIRMED so it doesn't show up in available orders anymore
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        
        return deliveryRepository.save(delivery);
    }

    @Transactional
    public void deleteOrder(Long orderId) {
        // Check if delivery exists and delete it first
        deliveryRepository.findByOrderId(orderId).ifPresent(delivery -> {
            deliveryRepository.delete(delivery);
        });
        
        // Delete order
        if (orderRepository.existsById(orderId)) {
            orderRepository.deleteById(orderId);
        } else {
            throw new RuntimeException("Order not found");
        }
    }

    public List<Order> getAvailableOrders() {
        // Assuming orders that are PENDING are available for pickup assignment
        return orderRepository.findByStatus(OrderStatus.PENDING);
    }

    @Transactional
    public Delivery updateStatus(Long deliveryId, String status) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        delivery.setStatus(status);
        
        if ("PICKED_UP".equalsIgnoreCase(status)) {
             delivery.getOrder().setStatus(OrderStatus.OUT_FOR_DELIVERY);
             orderRepository.save(delivery.getOrder());
        } else if ("DELIVERED".equalsIgnoreCase(status)) {
            delivery.setDeliveredTime(LocalDateTime.now());
            delivery.getOrder().setStatus(OrderStatus.DELIVERED);
            orderRepository.save(delivery.getOrder());
        }

        return deliveryRepository.save(delivery);
    }

    public List<Delivery> getDeliveriesByAgent(String agentEmail) {
        User agent = userRepository.findByEmail(agentEmail)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        return deliveryRepository.findByDeliveryAgentId(agent.getId());
    }
}
