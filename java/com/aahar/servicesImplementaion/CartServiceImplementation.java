package com.aahar.servicesImplementaion;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aahar.dao.*;
import com.aahar.dto.*;
import com.aahar.entities.*;
import com.aahar.services.CartService;
import com.aahar.services.DistanceService;
import com.aahar.custom_exception.*;

@Service
@Transactional
public class CartServiceImplementation implements CartService {

    @Autowired
    private CustomerDao customerDao;

    @Autowired
    private DishDao dishDao;

    @Autowired
    private CartDao cartDao;

    @Autowired
    private CartItemDao cartItemDao;
    
    @Autowired
    private RestaurantDao restaurantDao;
    
    private DistanceService distanceService;

    @Override
    public ApiResponse getCartByCustomerId(Long customerId) {
        Customer customer = customerDao.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Optional<Cart> cart = cartDao.findByCustomerId(customerId);

        return new ApiResponse(true, "Cart fetched", cart);
    }

    @Override
    public ApiResponse addItemToCart(Long customerId, CartItemDTO itemDTO) {
        Customer customer = customerDao.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Dish dish = dishDao.findById(itemDTO.getDishId())
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found"));
        
        Cart cart = cartDao.findByCustomerId(customerId).orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setCustomer(customer);
                    newCart.setRestaurant(dish.getMyRestaurant());
                    cartDao.save(newCart);
                    return newCart;
                });
        double deliveryCharge = distanceService.getDistanceInMeters(dish.getMyRestaurant().getLatitude(), dish.getMyRestaurant().getLongitude(), customer.getAddresses().getLatitude(), customer.getAddresses().getLongitude())*0.005;
        cart.setDeliveryCharge(deliveryCharge);
        if(cart.getRestaurant().getId()==dish.getMyRestaurant().getId()) {
        	if(cartItemDao.existsByCartIdAndDishId(cart.getId(),itemDTO.getDishId())) {
        		CartItem cartItem = cartItemDao.findByCartIdAndDishId(cart.getId(),itemDTO.getDishId());
        		cartItem.increaseItemCount();
        		return new ApiResponse(true,"Item added to cart");
              	}
        	else {
        		CartItem item = new CartItem();
        		item.setDish(dish);
        		item.setQuantity(1);
        		cart.addItem(item);
        		item.setCart(cart);
        		return new ApiResponse(true,"Item added to cart");
        		
        	}
    	}
        else {
        	return new ApiResponse(false,"Item should be from same restaurant");
        }
        
//        if(cartDao.existsByCustomerId(customerId)) {
//        	Cart cart = cartDao.findByCustomerId(customerId);
//        	
//        	
//        	if(cart.getRestaurant().getId()==dish.getMyRestaurant().getId()) {
//        		CartItem item = new CartItem();
//        		item.setDish(dish);
//        		item.setQuantity(itemDTO.getQuantity());
//        		cart.addItem(item);
//        		item.setCart(cart);
//        	}
// 
//        }
//        else {
//        	Cart cart = new Cart();
//        	
//        }
//
//        Cart cart = cartDao.findByCustomerId(customerId)
//                .orElseGet(() -> {
//                    Cart newCart = new Cart();
//                    newCart.setCustomer(customer);
//                    newCart.setRestaurant(dish.getMyRestaurant());
//                    return cartDao.save(newCart);
//                });
//
//        // Check if cart is for the same restaurant
//        if (!cart.getRestaurant().getId().equals(dish.getMyRestaurant().getId())) {
//            cart.clearItems();
//            cart.setRestaurant(dish.getMyRestaurant());
//        }
//
//        Optional<CartItem> existing = cart.getItems().stream()
//                .filter(item -> item.getDish().getId().equals(itemDTO.getDishId()))
//                .findFirst();
//
//        if (existing.isPresent()) {
//            existing.get().setQuantity(existing.get().getQuantity() + itemDTO.getQuantity());
//        } else {
//            CartItem newItem = new CartItem();
//            newItem.setDish(dish);
//            newItem.setQuantity(itemDTO.getQuantity());
//            newItem.setCart(cart);
//            cart.getItems().add(newItem);
//        }
//
//        cartDao.save(cart);
//        return new ApiResponse(true, "Item added to cart");
    }

    @Override
    public ApiResponse removeItemFromCart(Long customerId, Long dishId) {
        Customer customer = customerDao.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Cart cart = cartDao.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem cartItem =  cartItemDao.findByCartIdAndDishId(cart.getId(), dishId);
        if(cartItem.getQuantity()==1) {
        	cartItemDao.delete(cartItem);
        	
        }
        else {
        	cartItem.decreaseItemCount();
        }
//        cart.getItems().removeIf(item -> item.getDish().getId().equals(dishId));
        return new ApiResponse(true, "Item removed from cart");
    }

    @Override
    public ApiResponse clearCart(Long customerId) {
        Customer customer = customerDao.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Cart cart = cartDao.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        cartDao.delete(cart);
        return new ApiResponse(true, "Cart cleared");
    }

	@Override
	public ApiResponse checkForEmptyCart(Long customerId) {
		// TODO Auto-generated method stub
		
		System.out.println("ran");
		Cart cart = cartDao.findByCustomerId(customerId).orElseThrow(()->new ResourceNotFoundException("Invalid cart id"));
		System.out.println(cart.toString());
		if(!cartItemDao.existsByCartId(cart.getId())) {
			
    		cartDao.deleteById(cart.getId());
    		System.out.println("rr");
    	}
		return null;
	}

//    @Override
//    public ApiResponse syncCart(Long customerId, CartDTO localCart) {
//        Customer customer = customerDao.findById(customerId)
//                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
//
//        Cart cart = cartDao.findByCustomerId(customerId)
//                .orElseGet(() -> {
//                    Cart newCart = new Cart();
//                    newCart.setCustomer(customer);
//                    return cartDao.save(newCart);
//                });
//
//        cart.clearItems();
//
//        if (localCart.getRestaurantId() == null) {
//            throw new IllegalArgumentException("Restaurant ID must not be null.");
//        }
//
//        // ✅ Fetch restaurant from DB instead of creating transient one
//        Restaurant restaurant = restaurantDao.findById(localCart.getRestaurantId())
//                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
//
//        cart.setRestaurant(restaurant);
//
//        for (CartItemDTO itemDTO : localCart.getItems()) {
//            Dish dish = dishDao.findById(itemDTO.getDishId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Dish not found"));
//            CartItem item = new CartItem();
//            item.setDish(dish);
//            item.setQuantity(itemDTO.getQuantity());
//            item.setCart(cart);
//            cart.addItem(item);
//        }
//
//        cartDao.save(cart);
//        return new ApiResponse(true, "Cart synced successfully");
//    }

}
