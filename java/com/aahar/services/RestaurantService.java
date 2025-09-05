package com.aahar.services;

import java.util.List;

import com.aahar.dto.AddRestDTO;
import com.aahar.dto.AddRestaurantDTO;
import com.aahar.dto.ApiResponse;
import com.aahar.dto.RestaurantAddressDTO;
import com.aahar.dto.RestaurantInfoDTO;
import com.aahar.dto.StatusDTO;
//
//import com.aahar.dto.AddRestaurantDTO;
//import com.aahar.dto.ApiResponse;
//import com.aahar.dto.RestaurantInfoDTO;
//import com.aahar.dto.RestaurantOwnerLoginDTO;
//
public interface RestaurantService {

//	ApiResponse addRestaurant(AddRestaurantDTO dto);

	ApiResponse updateRestaurant(RestaurantInfoDTO restaurantDTO, Long id);

	ApiResponse updateRestaurantAddress(RestaurantAddressDTO addressdto, Long id);

	ApiResponse getRestaurantsByOwnerId(Long ownerId) ;

	ApiResponse deleteRestaurantByOwnerId(Long ownerId);

	ApiResponse getRestaurantsForCustomer(Long restaurantId);

	ApiResponse getRestaurantInSameCityAsCustomer(Long customerAddressId);

	ApiResponse updateRestaurantStatus(Long restaurantId, StatusDTO status);
	
//	ApiResponse saveOrUpdateRestaurant(AddRestaurantDTO dto);

	ApiResponse addRestaurant(AddRestDTO dto, Long id);

	

//	List<RestaurantInfoDTO> getRestaurantsByOwnerId(Long ownerId);
//	 RestaurantInfoDTO updateRestaurantById(Long ownerId, Long restaurantId, RestaurantInfoDTO dto);
//	 void deleteRestaurantById(Long ownerId, Long restaurantId);
//
}
