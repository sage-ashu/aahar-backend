package com.aahar.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aahar.entities.Restaurant;
import com.aahar.entities.RestaurantOwner;



public interface RestaurantDao extends JpaRepository<Restaurant, Long>{
	Optional<Restaurant> findByRestaurantOwnerId(Long ownerId);
    List<Restaurant> findByCity(String city);
//	Optional<RestaurantOwner> findByOwnerId(Long id);
   
	
}
