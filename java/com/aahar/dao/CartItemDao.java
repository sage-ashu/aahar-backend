package com.aahar.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aahar.entities.CartItem;

public interface CartItemDao extends JpaRepository<CartItem, Long> {

	boolean existsByCartIdAndDishId(Long id, Long dishId);

	CartItem findByCartIdAndDishId(Long id, Long dishId);

	boolean existsByCartId(Long cartId);

	int countByCartId(Long cartId);
}
