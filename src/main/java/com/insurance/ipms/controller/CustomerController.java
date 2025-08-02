

package com.insurance.ipms.controller;

import com.insurance.ipms.entity.Claim;
import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.entity.Policy;
import com.insurance.ipms.entity.PremiumCalculation;
import com.insurance.ipms.entity.User;
import com.insurance.ipms.repository.PremiumCalculationRepository;
import com.insurance.ipms.service.ClaimService;
import com.insurance.ipms.service.CustomerService;
import com.insurance.ipms.service.PolicyService;
import com.insurance.ipms.service.PremiumService;
import com.insurance.ipms.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final PolicyService policyService;
    private final PremiumService premiumService;
    private final CustomerService customerService;
    private final UserService userService;
    private final PremiumCalculationRepository premiumCalculationRepository;
    private final ClaimService claimService;
 
    public CustomerController(PolicyService policyService, PremiumService premiumService,
                              CustomerService customerService, UserService userService,
                              PremiumCalculationRepository premiumCalculationRepository, ClaimService claimService) {
        this.policyService = policyService;
        this.premiumService = premiumService;
        this.customerService = customerService;
        this.userService = userService;
        this.premiumCalculationRepository = premiumCalculationRepository;
        this.claimService = claimService;
    }

    private User getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Logged-in user not found."));
    }

    
    private boolean hasCustomerProfile(User user) {
        return user.getCustomer() != null;
    }

  
    @GetMapping("/dashboard")
    public String customerDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = getCurrentUser(userDetails);
        boolean isCustomer = hasCustomerProfile(currentUser);
        model.addAttribute("isCustomer", isCustomer); // Pass the flag to Thymeleaf

        // Add flash attributes from redirects if any
        if (model.containsAttribute("errorMessage")) {
            model.addAttribute("errorMessage", model.asMap().get("errorMessage"));
        }
        if (model.containsAttribute("successMessage")) {
            model.addAttribute("successMessage", model.asMap().get("successMessage"));
        }
        return "customer/dashboard";
    }

    @GetMapping("/policies")
    public String viewPolicies(Model model) {
        List<Policy> policies = policyService.getAllPolicies();
        model.addAttribute("policies", policies);
        return "customer/view_policies";
    }

    @PostMapping("/policies/calculatePremium")
    public String calculatePremium(@RequestParam("policyId") Long policyId,
                                   @RequestParam("age") int age,
                                   Model model, RedirectAttributes redirectAttributes) {
        try {
            BigDecimal adjustedPremium = premiumService.calculatePremium(policyId, age);
            model.addAttribute("policyId", policyId);
            model.addAttribute("adjustedPremium", adjustedPremium);
            Policy policy = policyService.getPolicyById(policyId)
                    .orElseThrow(() -> new RuntimeException("Policy not found."));
            model.addAttribute("policy", policy);
            return "customer/premium_result";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/policies";
        }
    }

    @GetMapping("/policy/buy/{policyId}")
    public String showCustomerDetailsForm(@PathVariable Long policyId,
                                          @RequestParam("adjustedPremium") BigDecimal adjustedPremium,
                                          Model model,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = getCurrentUser(userDetails);

        if (hasCustomerProfile(currentUser)) {
            
            model.addAttribute("customer", currentUser.getCustomer());
        } else {
            model.addAttribute("customer", new Customer());
        }
        model.addAttribute("policyId", policyId);
        model.addAttribute("adjustedPremium", adjustedPremium);
        return "customer/customer_details_form";
    }

    @PostMapping("/policy/confirmPurchase")
    public String confirmPurchase(@RequestParam("policyId") Long policyId,
                                  @RequestParam("adjustedPremium") BigDecimal adjustedPremium,
                                  @ModelAttribute("customer") Customer customerDetails,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(userDetails);

        Customer customer;
        if (hasCustomerProfile(currentUser)) {
            
            customer = currentUser.getCustomer();
            customer.setName(customerDetails.getName());
            customer.setEmail(customerDetails.getEmail());
            customer.setPhone(customerDetails.getPhone());
            customer.setAddress(customerDetails.getAddress());
            customerService.updateCustomer(customer.getCustomerId(), customer);
        } else {
          
            customer = customerService.createCustomer(customerDetails, currentUser);
            currentUser.setCustomer(customer);
            userService.saveUser(currentUser); 
        }

        Policy policy = policyService.getPolicyById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found."));

        PremiumCalculation premiumCalculation = new PremiumCalculation();
        premiumCalculation.setPolicy(policy);
        premiumCalculation.setCustomer(customer);
        premiumCalculation.setBasePremium(policy.getPremiumAmount());
        premiumCalculation.setAdjustedPremium(adjustedPremium);
        premiumCalculation.setPurchaseDate(LocalDate.now());
        premiumCalculationRepository.save(premiumCalculation);

        redirectAttributes.addFlashAttribute("successMessage", "Policy purchased successfully! You are now a customer.");
        return "customer/purchase_success";
    }

    @GetMapping("/claims")
    public String viewClaims(Model model, @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(userDetails);

        if (!hasCustomerProfile(currentUser)) {
            redirectAttributes.addFlashAttribute("errorMessage", "You must have a customer profile and purchased policy to submit or view claims.");
            return "redirect:/customer/dashboard"; // Redirect to dashboard if no customer profile
        }

        Customer customer = currentUser.getCustomer();
        List<PremiumCalculation> purchasedPolicies = premiumCalculationRepository.findByCustomer(customer);

        if (purchasedPolicies.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "No policy found. Please purchase a policy first to view claims.");
            return "redirect:/customer/dashboard"; // Redirect to dashboard if no policies
        }

        model.addAttribute("purchasedPolicies", purchasedPolicies);
        model.addAttribute("claims", claimService.getClaimsByCustomer(customer));
        model.addAttribute("policyService", policyService);
        return "customer/submit_claim";
    }

    @PostMapping("/claims/submit")
    public String submitClaim(@RequestParam("policyId") Long policyId,
                              @RequestParam("claimAmount") BigDecimal claimAmount,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {
            User currentUser = getCurrentUser(userDetails);
            Customer customer = currentUser.getCustomer();
            if (customer == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Customer profile not found. Cannot submit claim.");
                return "redirect:/customer/claims";
            }
            claimService.submitClaim(policyId, customer.getCustomerId(), claimAmount);
            redirectAttributes.addFlashAttribute("successMessage", "Claim submitted successfully! Awaiting admin review.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error submitting claim: " + e.getMessage());
        }
        return "redirect:/customer/claims";
    }


    @GetMapping("/profile")
    public String manageProfile(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = getCurrentUser(userDetails);

        if (!hasCustomerProfile(currentUser)) {
           
            model.addAttribute("message", "You need to purchase a policy to set up your profile. Please view available policies first.");
            return "customer/no_policy_found"; 
        }

       
        model.addAttribute("customer", currentUser.getCustomer());
        List<PremiumCalculation> purchasedPolicies = premiumCalculationRepository.findByCustomer(currentUser.getCustomer());
        model.addAttribute("purchasedPolicies", purchasedPolicies);
        return "customer/manage_profile"; 
    }

  
    @GetMapping("/profile/edit")
    public String editProfile(Model model, @AuthenticationPrincipal UserDetails userDetails) { // Removed RedirectAttributes
        User currentUser = getCurrentUser(userDetails);
        if (!hasCustomerProfile(currentUser)) {
       
            model.addAttribute("message", "You need to purchase a policy to edit your profile.");
            return "customer/no_policy_found"; 
        }
        model.addAttribute("customer", currentUser.getCustomer());
        return "customer/edit_profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute("customer") Customer customerDetails,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(userDetails);

        try {
            Customer customer;
            if (hasCustomerProfile(currentUser)) {
              
                customer = currentUser.getCustomer();
                customer.setName(customerDetails.getName());
                customer.setEmail(customerDetails.getEmail());
                customer.setPhone(customerDetails.getPhone());
                customer.setAddress(customerDetails.getAddress());
                customerService.updateCustomer(customer.getCustomerId(), customer);
            } else {
                
                customer = customerService.createCustomer(customerDetails, currentUser);
                currentUser.setCustomer(customer);
                userService.saveUser(currentUser);
            }
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating profile: " + e.getMessage());
        }
        return "redirect:/customer/profile";
    }
}