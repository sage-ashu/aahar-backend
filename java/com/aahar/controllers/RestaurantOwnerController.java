package com.aahar.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aahar.dto.ApiResponse;
import com.aahar.dto.PasswordUpdateDTO;
import com.aahar.dto.RestaurantOwnerLoginDTO;
import com.aahar.dto.RestaurantOwnerRegistrationDTO;
//import com.aahar.dto.RestaurantOwnerLoginResponseDTO;
import com.aahar.dto.RestaurantOwnerUpdateDTO;
import com.aahar.dto.UpdatePasswordDTO;
import com.aahar.security.JwtUtil;
import com.aahar.services.RestaurantOwnerService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

import com.aahar.dto.LoginDTO;
import com.aahar.dto.LoginResponseDTO;

@RestController
@RequestMapping("/owner")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class RestaurantOwnerController {
	
	private final JwtUtil jwtUtil;

	
	@Autowired
    private RestaurantOwnerService ownerService;
	
	//-1 Register owner
	   @PostMapping("/register")
	    public ResponseEntity<?> registerOwner(@RequestBody RestaurantOwnerRegistrationDTO dto) {
	        ApiResponse response = ownerService.registerOwner(dto);
	        return ResponseEntity.status(response.isSuccess() ? 201 : 400).body(response);
	    }
	
	
	
	// 0 Login owner
//	   @PostMapping("/login")
//	    public ResponseEntity<?> loginOwner(@RequestBody RestaurantOwnerLoginDTO dto) {
//		   System.out.println("DTO Email: " + dto.getEmail());
//		   System.out.println("DTO Password: " + dto.getPassword());
//	        ApiResponse response = ownerService.loginOwner(dto);
//	        return ResponseEntity.status(response.isSuccess() ? 201 : 400).body(response);
//	    }
	   @PostMapping("/login")
	    public ResponseEntity<?> login(@RequestBody LoginDTO loginRequest) {
	        LoginResponseDTO response = ownerService.login(loginRequest);
	        return ResponseEntity.ok(response);
	    }
	   
	
	//1.update owner details
	
	 @PutMapping("/update")
	    public ResponseEntity<?> updateOwnerDetails(@RequestBody RestaurantOwnerUpdateDTO dto,HttpServletRequest request) {
		 Long id = jwtUtil.extractUserIdFromRequest(request);
			if (id == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
		    }
	        ApiResponse response = ownerService.updateOwnerDetails(id, dto);
	        return ResponseEntity.status(response.isSuccess() ? 200 : 404).body(response);
	    }
	
	
	//2. update password
	 @PutMapping("/updatepassword")
	 public ResponseEntity<?> updateOwnerPassword(@RequestBody UpdatePasswordDTO dto, HttpServletRequest request) {
		 Long id = jwtUtil.extractUserIdFromRequest(request);
			if (id == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
		    }
	     ApiResponse response = ownerService.updateOwnerPassword(id, dto);
	     return ResponseEntity.status(response.isSuccess() ? 200 : 404).body(response);
	 }
	 
	 

	//3. get all details
	 // 
	 
	 @GetMapping("/profile")
	 public ResponseEntity<?> getOwnerDetails(HttpServletRequest request){
		 Long id = jwtUtil.extractUserIdFromRequest(request);
			if (id == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
		    }
		 ApiResponse response = ownerService.getOwnerDetails(id);
	     return ResponseEntity.status(response.isSuccess() ? 200 : 404).body(response);
	 }
	 
	
}
