
package com.insurance.ipms.service;

import com.insurance.ipms.repository.CustomerRepository;
import com.insurance.ipms.repository.UserRepository;
import com.insurance.ipms.entity.Claim;
import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.entity.PremiumCalculation;
import com.insurance.ipms.entity.User;
import com.insurance.ipms.repository.ClaimRepository; // Import ClaimRepository
import com.insurance.ipms.repository.PremiumCalculationRepository; // Import PremiumCalculationRepository
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService{

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository; 
    private final ClaimRepository claimRepository; 
    private final PremiumCalculationRepository premiumCalculationRepository; 

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository,
                           UserRepository userRepository, 
                           ClaimRepository claimRepository, 
                           PremiumCalculationRepository premiumCalculationRepository) { 
        this.customerRepository = customerRepository;
        this.userRepository = userRepository; 
        this.claimRepository = claimRepository; 
        this.premiumCalculationRepository = premiumCalculationRepository; 
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    @Transactional
    public Customer createCustomer(Customer customer, User user) {
        Customer savedCustomer = customerRepository.save(customer);
        // Link user to this new customer if not already linked
        if (user.getCustomer() == null) {
            user.setCustomer(savedCustomer);
            userRepository.save(user); // Explicitly save the user to update the link in the User entity
        }
        return savedCustomer;
    }

    @Transactional
    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        customer.setName(customerDetails.getName());
        customer.setEmail(customerDetails.getEmail());
        customer.setPhone(customerDetails.getPhone());
        customer.setAddress(customerDetails.getAddress());
        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customerToDelete = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        List<Claim> associatedClaims = claimRepository.findByCustomer(customerToDelete);
        claimRepository.deleteAll(associatedClaims);

        
        List<PremiumCalculation> associatedPremiumCalculations = premiumCalculationRepository.findByCustomer(customerToDelete);
        premiumCalculationRepository.deleteAll(associatedPremiumCalculations);

        User associatedUser = customerToDelete.getUser();

        customerRepository.deleteById(id);

        if (associatedUser != null) {
            userRepository.delete(associatedUser);
        }
    }


}