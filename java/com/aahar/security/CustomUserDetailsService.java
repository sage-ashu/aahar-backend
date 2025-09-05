package com.aahar.security;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.aahar.dao.CustomerDao;
import com.aahar.dao.RestaurantOwnerDao;
import com.aahar.entities.Customer;
import com.aahar.entities.RestaurantOwner;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerDao customerDao;
    private final RestaurantOwnerDao ownerDao;

    public CustomUserDetailsService(CustomerDao customerDao, RestaurantOwnerDao ownerDao) {
        this.customerDao = customerDao;
        this.ownerDao = ownerDao;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Try to find Customer
        Customer customer = customerDao.findByEmail(email);
        if (customer != null) {
            return org.springframework.security.core.userdetails.User
                .withUsername(customer.getEmail())
                .password(customer.getPassword())
                .roles(customer.getRole().replace("ROLE_", ""))
                .build();
        }

        // Try to find RestaurantOwner
        RestaurantOwner owner = ownerDao.findByEmail(email).orElseThrow();
        if (owner != null) {
            return org.springframework.security.core.userdetails.User
                .withUsername(owner.getEmail())
                .password(owner.getPassword())
                .roles(owner.getRole().replace("ROLE_", ""))
                .build();
        }

        // If neither is found
        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}

