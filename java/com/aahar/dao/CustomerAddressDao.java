package com.aahar.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aahar.entities.CustomerAddress;

public interface CustomerAddressDao extends JpaRepository<CustomerAddress,Long> {

	CustomerAddress findByCustomerId(Long customerId);

	boolean existsByCustomerId(Long id);

	void deleteByCustomerId(Long id);

}
