   package com.aahar.servicesImplementaion;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aahar.dao.CustomerAddressDao;
import com.aahar.dao.CustomerDao;
import com.aahar.dto.CustomerAddressDTO;
import com.aahar.dto.CustomerAddressEditDTO;
import com.aahar.entities.Customer;
import com.aahar.entities.CustomerAddress;
import com.aahar.services.CustomerAddressService;

import lombok.AllArgsConstructor;

@Service
@Transactional
@AllArgsConstructor
public class CustomerAddressServiceimplementation implements CustomerAddressService {
	private CustomerAddressDao customeraddressDao ;
	private CustomerDao customerDao;
	private final ModelMapper modelMapper;
	@Override
	public CustomerAddressDTO addCustomerAddress(Long id,CustomerAddressDTO dto) {
	    CustomerAddress address = modelMapper.map(dto, CustomerAddress.class);

	    // Fetch the Customer from DB using findById
	    if (id != null) {
	        Optional<Customer> optionalCustomer = customerDao.findById(id);

	        if (optionalCustomer.isPresent()) {
	            address.setCustomer(optionalCustomer.get());
	        } else {
	            throw new RuntimeException("Customer with ID " + id + " not found.");
	        }
	    }

	    CustomerAddress saved = customeraddressDao.save(address);
	    return modelMapper.map(saved, CustomerAddressDTO.class);
	}

	@Override
	 public List<CustomerAddressDTO> getAllCustomerAddresses() {
        return customeraddressDao.findAll()
                .stream()
                .map(address -> modelMapper.map(address, CustomerAddressDTO.class))
                .collect(Collectors.toList());
    }

	@Override
	public CustomerAddressEditDTO editCustomerAddress(Long id, CustomerAddressEditDTO dto) {
	    CustomerAddress existing = customeraddressDao.findByCustomerId(id);

	    // Map editable fields only
	    modelMapper.map(dto, existing);

	    // Do NOT modify customerId during edit

	    CustomerAddress updated = customeraddressDao.save(existing);

	    return modelMapper.map(updated, CustomerAddressEditDTO.class);
	}
	@Override
	public void deleteCustomerAddress(Long id) {
		  if (!customeraddressDao.existsByCustomerId(id)) {
	            throw new RuntimeException("Customer Address not found with customer id: " + id);
	        }
		  CustomerAddress address = customeraddressDao.findByCustomerId(id);
		  
		  Customer customer = customerDao.findById(id).orElseThrow();
		  customer.setAddresses(null);
		  address.setCustomer(null);
	      customeraddressDao.delete(address);
	    }
	@Override
	public CustomerAddressDTO getAddressByCustomerId(Long customerId) {
		CustomerAddress addresses = customeraddressDao.findByCustomerId(customerId);
        return modelMapper.map(addresses, CustomerAddressDTO.class);
  
    }


}
