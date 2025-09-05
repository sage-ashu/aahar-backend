package com.aahar.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.aahar.custom_exception.ResourceNotFoundException;
import com.aahar.dto.AddRestDTO;
import com.aahar.dto.AddRestaurantDTO;
import com.aahar.dto.ApiResponse;
import com.aahar.dto.RestaurantAddressDTO;
import com.aahar.dto.RestaurantInfoDTO;
import com.aahar.dto.StatusDTO;
import com.aahar.entities.Restaurant;
import com.aahar.security.JwtUtil;
import com.aahar.services.RestaurantService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;



@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/owner/restaurant")
@AllArgsConstructor
public class RestaurantController {
	
	private final JwtUtil jwtUtil;
	
    @Autowired
    private RestaurantService restaurantService;

    
    
//    //This api adds the restaurant info , if already presents then it updates it 
//    @PostMapping("/saveOrUpdate")
//    public ResponseEntity<?> saveOrUpdateRestaurant(HttpServletRequest request,@RequestBody AddRestaurantDTO dto) {
//    	Long id = jwtUtil.extractUserIdFromRequest(request);
//		if (id == null) {
//	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
//	    }
//        try {
//        	System.out.println(dto.toString());
//            ApiResponse response = restaurantService.saveOrUpdateRestaurant(dto);
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(new ApiResponse(false, "Failed to save/update restaurant: " + e.getMessage()));
//        }
//    }
    @PostMapping("/addRestaurant")
    public ResponseEntity<?> addRestaurant(@RequestBody AddRestDTO dto,HttpServletRequest request){
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
    	try {
            ApiResponse response = restaurantService.addRestaurant(dto,id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(false, "Failed to save/update restaurant: " + e.getMessage()));
        }
    }

    
    //2.Update Restaurant by ownerId and RestaurantId
    
  @PutMapping("/updateRestaurant")
  public ResponseEntity<?> updateRestaurantById(HttpServletRequest request, @RequestBody RestaurantInfoDTO restaurantDTO) 
  {	
	  Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }

      try {
           restaurantService.updateRestaurant(restaurantDTO,id);
          return ResponseEntity.ok("Restaurant updated successfully");
          }catch (IllegalArgumentException e) 
      {
          ApiResponse response = new ApiResponse(false, e.getMessage(), null);
          return ResponseEntity.badRequest().body(response);
          
      } catch (Exception e) {
          ApiResponse response = new ApiResponse(false, "Internal server error", null);
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
      }
  }
  
  //3. update restaurant address for owner
  @PutMapping("/updateAddress")
  public ResponseEntity<?> updateRestaurantAddressById(HttpServletRequest request,@RequestBody RestaurantAddressDTO addressdto)
  {
	  Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
	  try {
		  restaurantService.updateRestaurantAddress(addressdto,id);
		  return ResponseEntity.ok("Restaurant Address updated successfully");
	  }catch (IllegalArgumentException e)
	  {
		  ApiResponse response = new ApiResponse(false, e.getMessage(), null);
          return ResponseEntity.badRequest().body(response);
	  }catch (Exception e)
	  {
		  ApiResponse response = new ApiResponse(false, "Internal server error", null);
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
      }
  }
  

  @GetMapping("/getRestaurant")
  public ResponseEntity<?> restaurantDetailsForOwner(HttpServletRequest request) {
      Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
      try {
          ApiResponse restaurant = restaurantService.getRestaurantsByOwnerId(id);
          return ResponseEntity.ok(restaurant); // ✅ FIXED
      } catch (RuntimeException e) {
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
              .body(new ApiResponse(false, "Error: " + e.getMessage()));
      }
  }


   
    //5.Delete Restaurant By Id
   @DeleteMapping("/deleteRestaurant")
   public ResponseEntity<?> deleteRestaurant(HttpServletRequest request)
   {
	   Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
	   try 
	   {
		 restaurantService.deleteRestaurantByOwnerId(id);
		 ApiResponse response = new ApiResponse(true, "Restaurant deleted successfully",null);
		 return ResponseEntity.ok(response);
	   }catch (IllegalArgumentException e) {
	    ApiResponse response =new ApiResponse(false, e.getMessage(), null);
	    return ResponseEntity.badRequest().body(response);
	   }catch (Exception e) {
		ApiResponse response = new ApiResponse(false,"Error fetching restaurants"+ e.getMessage());
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	   }
	   
   }
   
   //6.Get Restaurant Details for Customer
   @GetMapping("/getRestaurantById/{restaurantId}")
   public ResponseEntity<?> getRestaurantsForCustomer(@PathVariable Long restaurantId) {
       try {
           ApiResponse response = restaurantService.getRestaurantsForCustomer(restaurantId);
           return ResponseEntity.ok(response);
       } catch (IllegalArgumentException e) {
           ApiResponse response = new ApiResponse(false, e.getMessage(), null);
           return ResponseEntity.badRequest().body(response);
       } catch (Exception e) {
           ApiResponse response = new ApiResponse(false, "Error fetching restaurants: " + e.getMessage(), null);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
       }
   }

//    7.get all restaurants in the same city as user
   @GetMapping("/restaurantInCity")
   public ResponseEntity<?> getRestaurantsInSameCityAsCustomer(HttpServletRequest request)
   {
	   Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
	   try {
		   ApiResponse response=restaurantService.getRestaurantInSameCityAsCustomer(id);
		   return ResponseEntity.ok(response);
	   }catch (ResourceNotFoundException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body(new ApiResponse(false, e.getMessage(), null));
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(new ApiResponse(false, "Error: " + e.getMessage(), null));
	        }
	   
   }
   


//8. update restaurant availability status
    @PutMapping("/updateStatus")
    public ResponseEntity<?> updateRestaurantStatus(HttpServletRequest request, @RequestBody StatusDTO status )
    {  
    	Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
    	try {
    		ApiResponse response=restaurantService.updateRestaurantStatus(id,status);
    		return ResponseEntity.ok(response);
    	}catch (ResourceNotFoundException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body(new ApiResponse(false, e.getMessage(), null));
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(new ApiResponse(false, "Error: " + e.getMessage(), null));
	        }
    	
    }
}
	
   


// 0. add restaurant by owner
// 1. get all restaurants in the same city as user
// 2. get restaurant details for owner
// 3. get restaurant details for customer
// 4. update restaurant details for owner
// 5. update restaurant address for owner
// 6. delete restaurant
// 7. update restaurant availability status
