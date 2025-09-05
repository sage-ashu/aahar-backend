package com.aahar.services;

import java.util.List;

import com.aahar.dto.AddOrderDTO;
import com.aahar.dto.AddOrderDetailsDTO;
import com.aahar.dto.ApiResponse;
import com.aahar.dto.OrderDetailsDTO;
import com.aahar.entities.CartItem;

public interface OrderDetailsService {

	void addOrderDetails(Long orderId,List<AddOrderDetailsDTO> orderDetails);

	void placeOrderDetails(Long id, List<CartItem> cartItems);

}
