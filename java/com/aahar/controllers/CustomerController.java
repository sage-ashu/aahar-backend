package com.aahar.controllers;

import org.springframework.http.HttpStatus;
import com.aahar.dto.LoginResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//import com.aahar.dto.AddressDTO;
import com.aahar.dto.ApiResponse;
//import com.aahar.dto.CustomerDTO;
import com.aahar.dto.LoginDTO;
import com.aahar.dto.CustomerRegisterDTO;
import com.aahar.dto.UpdatePasswordDTO;
import com.aahar.dto.updateCustomerDTO;
import com.aahar.security.JwtUtil;
import com.aahar.services.CustomerService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

@RequestMapping("/customer")
@RestController
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CustomerController {

	public final CustomerService customerService;
	private final JwtUtil jwtUtil;




	// view customer profile
	@GetMapping("/profile")
	public ResponseEntity<?> customerProfile(HttpServletRequest request) {
		Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
		return ResponseEntity.ok(customerService.customerProfile(id));
	}

	// delete customer
	@DeleteMapping("/delete")
	public ResponseEntity<?> deleteCustomer(HttpServletRequest request) {
		Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
		return ResponseEntity.ok(customerService.deleteCustomer(id));
	}

	// change password
	@PutMapping("/updatePassword")
	public ResponseEntity<?> updatePassword(HttpServletRequest request, @RequestBody UpdatePasswordDTO dto) {
		Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(customerService.updatePassword(id, dto));
	}

	// update profile
	@PutMapping("/updateProfile")
	public ResponseEntity<?> updateProfile(HttpServletRequest request, @RequestBody updateCustomerDTO dto) {
		Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(customerService.updateProfile(id, dto));

	}
	
	
	
	
	//Register user
	@PostMapping("/register")
	public ResponseEntity<ApiResponse> registerCustomer(@RequestBody CustomerRegisterDTO dto){
		return ResponseEntity.status(HttpStatus.CREATED).body(customerService.registerCustomer(dto));
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginDTO loginRequest) {
	    // Delegate login logic to service layer
	    LoginResponseDTO response = customerService.login(loginRequest);
	    return ResponseEntity.ok(response);
	}

	
	
}
