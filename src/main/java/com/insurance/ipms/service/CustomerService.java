package com.insurance.ipms.service;

import java.util.List;
import java.util.Optional;

import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.entity.User;

public interface CustomerService {

	 public List<Customer> getAllCustomers();
	 public Optional<Customer> getCustomerById(Long id);
	 public Customer createCustomer(Customer customer, User user);
	 public Customer updateCustomer(Long id, Customer customerDetails);
	 public void deleteCustomer(Long id);
}
