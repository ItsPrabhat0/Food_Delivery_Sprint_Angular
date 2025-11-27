package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public List<Order> placeOrder(String email, String deliveryAddress) {
        Cart cart = cartService.getCartByUser(email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        List<Order> orders = new ArrayList<>();

        // Group cart items by restaurant
        Map<Restaurant, List<CartItem>> itemsByRestaurant = cart.getItems().stream()
                .collect(Collectors.groupingBy(item -> item.getMenuItem().getRestaurant()));

        for (Map.Entry<Restaurant, List<CartItem>> entry : itemsByRestaurant.entrySet()) {
            Restaurant restaurant = entry.getKey();
            List<CartItem> cartItems = entry.getValue();

            Order order = new Order();
            order.setUser(user);
            order.setRestaurant(restaurant);
            order.setDeliveryAddress(deliveryAddress);
            order.setStatus(OrderStatus.PENDING);

            List<OrderItem> orderItems = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;

            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setMenuItem(cartItem.getMenuItem());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPrice(cartItem.getPrice());
                
                orderItems.add(orderItem);
                total = total.add(cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            }

            order.setItems(orderItems);
            order.setTotalPrice(total);
            
            orders.add(orderRepository.save(order));
        }

        cartService.clearCart(email);
        return orders;
    }

    public List<Order> getUserOrders(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderRepository.findByUserIdOrderByOrderTimeDesc(user.getId());
    }
    
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
}
