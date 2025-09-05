package com.aahar.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aahar.dao.RestaurantDao;
import com.aahar.dto.AddOrderDTO;
import com.aahar.dto.CustomerOrderResponseDTO;
import com.aahar.dto.RatingDTO;
import com.aahar.dto.RestaurantOrderResponseDTO;
import com.aahar.dto.UpdateOrderStatusDTO;
import com.aahar.entities.Restaurant;
import com.aahar.security.JwtUtil;
import com.aahar.services.OrdersService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/order")
@AllArgsConstructor
public class OrdersController {

    private final OrdersService ordersService;
    private final JwtUtil jwtUtil;
    private final RestaurantDao restaurantDao;


    // 1. Add Order
//    @PostMapping("/add")
//    public ResponseEntity<?> addOrder(@RequestBody AddOrderDTO orderDTO) {
//        ordersService.addOrder(orderDTO);
//        return ResponseEntity.ok("Order placed successfully");
//    }
//    
    @PostMapping("/placeOrder")
    public ResponseEntity<?> placeOrder(HttpServletRequest request) {
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
        ordersService.placeOrder(id);
        return ResponseEntity.ok("Order placed successfully");
    }

    // 2. Get orders by Customer ID
    @GetMapping("/customerOrders")
    public ResponseEntity<?> getOrdersByCustomer(HttpServletRequest request) {
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
        List<CustomerOrderResponseDTO> orders = ordersService.getCustomerOrders(id);
        return ResponseEntity.ok(orders);
    }

    // 3. Get orders by Restaurant ID
    @GetMapping("/restaurant")
    public ResponseEntity<?> getOrdersByRestaurant(HttpServletRequest request) {
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
		Restaurant restaurant = restaurantDao.findByRestaurantOwnerId(id).orElseThrow();
    	List<RestaurantOrderResponseDTO> orders = ordersService.getRestaurantOrders(restaurant.getId());
        return ResponseEntity.ok(orders);
    }

    // 4. Update Order Status
    @PutMapping("/status/{orderId}")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId,
                                               @RequestBody UpdateOrderStatusDTO dto) {
        ordersService.updateOrderStatus(orderId, dto.getStatus());
        return ResponseEntity.ok("Order status updated successfully.");
    }
    
    @PutMapping("/rating")
    public ResponseEntity<?> rating(@RequestBody RatingDTO ratingDTO){
    	ordersService.updateRating(ratingDTO);
    	return ResponseEntity.ok("rating updated");
    }
}
