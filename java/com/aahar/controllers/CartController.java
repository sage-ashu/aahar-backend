package com.aahar.controllers;

import com.aahar.dto.*;
import com.aahar.security.JwtUtil;
import com.aahar.services.CartService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/cart")
@AllArgsConstructor
public class CartController {

    private CartService cartService;

    private final JwtUtil jwtUtil;

    @GetMapping("/getCart")
    public ResponseEntity<?> getCart(HttpServletRequest request) {
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
        return ResponseEntity.ok(cartService.getCartByCustomerId(id));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(HttpServletRequest request,@RequestBody CartItemDTO itemDTO) {
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
        return ResponseEntity.ok(cartService.addItemToCart(id, itemDTO));
    }

    @DeleteMapping("/remove/{dishId}")
    public ResponseEntity<?> removeItem(HttpServletRequest request, @PathVariable Long dishId) {
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
    	ApiResponse response = cartService.removeItemFromCart(id, dishId);
    	cartService.checkForEmptyCart(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(HttpServletRequest request) {
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
        return ResponseEntity.ok(cartService.clearCart(id));
    }

//    @PostMapping("/sync/{customerId}")
//    public ResponseEntity<?> syncCart(@PathVariable Long customerId,
//                                      @RequestBody CartDTO cartDTO) {
//        return ResponseEntity.ok(cartService.syncCart(customerId, cartDTO));
//    }
}
