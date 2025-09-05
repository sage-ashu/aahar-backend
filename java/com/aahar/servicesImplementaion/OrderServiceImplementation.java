package com.aahar.servicesImplementaion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aahar.custom_exception.ResourceNotFoundException;
import com.aahar.dao.CartDao;
import com.aahar.dao.CustomerAddressDao;
import com.aahar.dao.CustomerDao;
import com.aahar.dao.DishDao;
import com.aahar.dao.OrdersDao;
import com.aahar.dao.RestaurantDao;
import com.aahar.dto.CustomerOrderResponseDTO;
import com.aahar.dto.RatingDTO;
import com.aahar.dto.AddOrderDTO;
import com.aahar.dto.AddOrderDetailsDTO;
import com.aahar.dto.RestaurantOrderResponseDTO;
import com.aahar.entities.Cart;
import com.aahar.entities.CartItem;
import com.aahar.entities.Customer;
import com.aahar.entities.CustomerAddress;
import com.aahar.entities.Dish;
import com.aahar.entities.OrderStatus;
import com.aahar.entities.Orders;
import com.aahar.entities.Restaurant;
import com.aahar.services.DistanceService;
import com.aahar.services.OrderDetailsService;
import com.aahar.services.OrdersService;

import lombok.AllArgsConstructor;
@Service
@Transactional
@AllArgsConstructor
public class OrderServiceImplementation implements OrdersService {
	private OrdersDao ordersDao;
	private ModelMapper modelMapper;
	private final DistanceService distanceService;
	private CustomerAddressDao customerAddressDao;
	private RestaurantDao restaurantDao;
	private DishDao dishDao;
	private OrderDetailsService orderDetailService;
	private CustomerDao customerDao;
	private CartDao cartDao;

	@Override
	public List<CustomerOrderResponseDTO> getCustomerOrders(Long customerId) {
		// TODO Auto-generated method stub
		List<Orders> orders = ordersDao.findAll();
		List<CustomerOrderResponseDTO> customerOrders = new ArrayList<>();
		for(Orders o : orders) {
			if(o.getCustomer().getId()==customerId) {
//				CustomerOrderResponseDTO dto = new CustomerOrderResponseDTO();
//				dto.setRestaurantName(o.getRestaurant().getRestaurantName());   
				
				customerOrders.add(modelMapper.map(o, CustomerOrderResponseDTO.class));
				customerOrders.get(customerOrders.size()-1).setRestaurantName(o.getRestaurant().getRestaurantName());
			}
		}
		return customerOrders;
	}

	@Override
	public List<RestaurantOrderResponseDTO> getRestaurantOrders(Long restaurantId) {
		// TODO Auto-generated method stub
		List<Orders> orders = ordersDao.findAll();
		List<RestaurantOrderResponseDTO> restaurantOrders = new ArrayList<>();
		for(Orders o : orders) {
			if(o.getRestaurant().getId()==restaurantId) {
//				CustomerOrderResponseDTO dto = new CustomerOrderResponseDTO();
//				dto.setRestaurantName(o.getRestaurant().getRestaurantName());   
				
				restaurantOrders.add(modelMapper.map(o, RestaurantOrderResponseDTO.class));
//				restaurantOrders.get(restaurantOrders.size()-1).setRestaurantName(o.getRestaurant().getRestaurantName());
			}
		}
		return restaurantOrders;
	}

	@Override
	public void placeOrder(Long customerId) {
		// TODO Auto-generated method stub
		Customer customer = customerDao.findById(customerId).orElseThrow(()->new ResourceNotFoundException("Invalid customer ID"));
		CustomerAddress customerAddress = customerAddressDao.findByCustomerId(customerId);
		Cart cart = cartDao.findByCustomerId(customerId).orElseThrow(()->new ResourceNotFoundException("Invalid cart ID"));
		Restaurant restaurant = cart.getRestaurant();
		int distanceInMeters = distanceService.getDistanceInMeters(restaurant.getLatitude(), restaurant.getLongitude(), customerAddress.getLatitude(), customerAddress.getLongitude());
		Orders order = new Orders();
		order.setCustomer(customer);
		order.setDeliveryDistance(distanceInMeters);
		order.setRestaurant(restaurant);
		Double deliveryCharge = distanceInMeters*0.005;
		order.setDeliveryCharge(deliveryCharge);
		ordersDao.save(order);
		List<CartItem> cartItems = cart.getItems();
		double orderAmount = 0;
		for(CartItem item : cartItems) {
			Dish dish = dishDao.findById(item.getDish().getId()).orElseThrow(()-> new ResourceNotFoundException("Dish not found"));
			orderAmount += dish.getDishPrice()*item.getQuantity();
		}
		order.setOrderAmount(orderAmount);
		order.setOrderTotal(orderAmount+deliveryCharge);
		customer.addOrders(order);
		orderDetailService.placeOrderDetails(order.getId(),cartItems);

		
	}
	@Override
	public void addOrder(AddOrderDTO orderDTO) {
		// TODO Auto-generated method stub
		CustomerAddress customerAddress = customerAddressDao.findById(orderDTO.getCustomerAddressId()).orElseThrow(()-> new ResourceNotFoundException("Invalid address ID"));
		Customer customer = customerAddress.getCustomer();
		Restaurant restaurant = restaurantDao.findById(orderDTO.getRestaurantId()).orElseThrow(()->new ResourceNotFoundException("Invalid restauarnt ID"));
		System.out.println("here");
		int distanceInMeters = distanceService.getDistanceInMeters(restaurant.getLatitude(), restaurant.getLongitude(), customerAddress.getLatitude(), customerAddress.getLongitude());
		Orders order = new Orders();
		order.setCustomer(customer);
		order.setRestaurant(restaurant);
		System.out.println(distanceInMeters);
		order.setDeliveryDistance(distanceInMeters);
		Double deliveryCharge = distanceInMeters*0.005;
		order.setDeliveryCharge(deliveryCharge);
		System.out.println(order.toString());
		ordersDao.save(order);
		List<AddOrderDetailsDTO> orderDetails = orderDTO.getDetails();
		double orderAmount = 0;
		for(AddOrderDetailsDTO detail : orderDetails) {
			Dish dish = dishDao.findById(detail.getDishId()).orElseThrow(()-> new ResourceNotFoundException("Dish not found"));
			orderAmount += dish.getDishPrice()*detail.getQuantity();
		}
		order.setOrderAmount(orderAmount);
		order.setOrderTotal(orderAmount+deliveryCharge);
		customer.addOrders(order);
		orderDetailService.addOrderDetails(order.getId(),orderDTO.getDetails());
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	//To update status of order this api works with enum
    public void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Orders order = ordersDao.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(newStatus);
        ordersDao.save(order);
    }

	@Override
	public void updateRating(RatingDTO ratingDTO) {
		// TODO Auto-generated method stub
		Orders order = ordersDao.findById(ratingDTO.getOrderId())
	            .orElseThrow(() -> new RuntimeException("Order not found"));
		order.setRating(ratingDTO.getRating());
		order.getRestaurant().setRatingSum(order.getRestaurant().getRatingSum()+ratingDTO.getRating());
		order.getRestaurant().increaseNoOfRatings();
	}


}
