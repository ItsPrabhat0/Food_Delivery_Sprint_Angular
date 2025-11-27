package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "carts")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    private BigDecimal totalPrice = BigDecimal.ZERO;
    


public void calculateTotal() {
    totalPrice = items.stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
}



public Long getId() {
	return id;
}



public void setId(Long id) {
	this.id = id;
}



public User getUser() {
	return user;
}



public void setUser(User user) {
	this.user = user;
}



public List<CartItem> getItems() {
	return items;
}



public void setItems(List<CartItem> items) {
	this.items = items;
}



public BigDecimal getTotalPrice() {
	return totalPrice;
}



public void setTotalPrice(BigDecimal totalPrice) {
	this.totalPrice = totalPrice;
}






}
