package com.aahar.controllers;

import java.util.List;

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
import org.springframework.web.bind.annotation.RestController;
import com.aahar.dto.CustomerAddressDTO;
import com.aahar.dto.CustomerAddressEditDTO;
import com.aahar.security.JwtUtil;
import com.aahar.services.CustomerAddressService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping("/api/customerAddress")
@CrossOrigin(origins = "*")
public class CustomerAddressConttroller {
	private final CustomerAddressService customerAddressService;
	private final JwtUtil jwtUtil;
	
	//1. Add Address
	@PostMapping("/addAddress")
    public ResponseEntity<?> addCustomerAddress(HttpServletRequest request,@RequestBody CustomerAddressDTO dto) {
		Long id = jwtUtil.extractUserIdFromRequest(request);
		if (id == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
	    }
		return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerAddressService.addCustomerAddress(id,dto));
    }
	//2.Edit address
	 @PutMapping("/editAddress")
	    public ResponseEntity<?> editCustomerAddress(HttpServletRequest request, @RequestBody CustomerAddressEditDTO dto) {
		 Long id = jwtUtil.extractUserIdFromRequest(request);
			if (id == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
		    }   
		 return ResponseEntity.ok(customerAddressService.editCustomerAddress(id, dto));
	    }
	//3. Delete Address
	 @DeleteMapping("/deleteAddress")
	    public ResponseEntity<String> deleteCustomerAddress(HttpServletRequest request) {
		 Long id = jwtUtil.extractUserIdFromRequest(request);
			if (id == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
		    }    
		 customerAddressService.deleteCustomerAddress(id);
	        return ResponseEntity.ok("Customer address deleted successfully");
	    }
	//4.get list of addresses
//	 @GetMapping
//	    public ResponseEntity<List<CustomerAddressDTO>> getAllCustomerAddresses() {
//	        List<CustomerAddressDTO> addresses = customerAddressService.getAllCustomerAddresses();
//	        if (addresses.isEmpty()) {
//	            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
//	        }
//	        return ResponseEntity.ok(addresses);
//	    }
	  @GetMapping("/customerAddress")
	    public ResponseEntity<?> getAddressesByCustomerId(HttpServletRequest request) {
		  Long id = jwtUtil.extractUserIdFromRequest(request);
			if (id == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token or missing user ID");
		    } 
	        CustomerAddressDTO address = customerAddressService.getAddressByCustomerId(id);
	        return ResponseEntity.ok(address);
	    }
	  
}
