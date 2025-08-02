
package com.insurance.ipms.controller;

import com.insurance.ipms.entity.Claim;
import com.insurance.ipms.entity.Customer;
import com.insurance.ipms.entity.Policy;
import com.insurance.ipms.entity.User;
import com.insurance.ipms.service.ClaimService;
import com.insurance.ipms.service.CustomerService;
import com.insurance.ipms.service.PolicyService;
import com.insurance.ipms.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final PolicyService policyService;
    private final ClaimService claimService;
    private final CustomerService customerService;
    private final UserService userService;

    public AdminController(PolicyService policyService, ClaimService claimService,
                           CustomerService customerService, UserService userService) {
        this.policyService = policyService;
        this.claimService = claimService;
        this.customerService = customerService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    // --- Manage Policies ---
    @GetMapping("/policies")
    public String managePolicies(Model model) {
        List<Policy> policies = policyService.getAllPolicies();
        model.addAttribute("policies", policies);
        model.addAttribute("policy", new Policy()); // For the add form
        return "admin/manage_policies";
    }

    @PostMapping("/policies/add")
    public String addPolicy(@ModelAttribute Policy policy, RedirectAttributes redirectAttributes) {
        try {
            policyService.addPolicy(policy);
            redirectAttributes.addFlashAttribute("successMessage", "Policy added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error adding policy: " + e.getMessage());
        }
        return "redirect:/admin/policies";
    }

    @GetMapping("/policies/edit/{id}")
    public String editPolicyForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return policyService.getPolicyById(id).map(policy -> {
            model.addAttribute("policy", policy);
            return "admin/edit_policy";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "Policy not found.");
            return "redirect:/admin/policies";
        });
    }

    @PostMapping("/policies/update/{id}")
    public String updatePolicy(@PathVariable Long id, @ModelAttribute Policy policy, RedirectAttributes redirectAttributes) {
        try {
            policyService.updatePolicy(id, policy);
            redirectAttributes.addFlashAttribute("successMessage", "Policy updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating policy: " + e.getMessage());
        }
        return "redirect:/admin/policies";
    }

    @PostMapping("/policies/delete/{id}")
    public String deletePolicy(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            policyService.deletePolicy(id);
            redirectAttributes.addFlashAttribute("successMessage", "Policy deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting policy: " + e.getMessage());
        }
        return "redirect:/admin/policies";
    }

    // --- Process Claims ---
    @GetMapping("/claims")
    public String processClaims(Model model) {
        List<Claim> pendingClaims = claimService.getAllPendingClaims();
        model.addAttribute("claims", pendingClaims);
        return "admin/process_claims";
    }

    @PostMapping("/claims/updateStatus/{id}")
    public String updateClaimStatus(@PathVariable Long id,
                                    @RequestParam("status") Claim.ClaimStatus status,
                                    RedirectAttributes redirectAttributes) {
        try {
            claimService.updateClaimStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Claim status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating claim status: " + e.getMessage());
        }
        return "redirect:/admin/claims";
    }

    // --- Manage Customers ---
    @GetMapping("/customers")
    public String manageCustomers(Model model) {
        List<Customer> customers = customerService.getAllCustomers();
        model.addAttribute("customers", customers);
        return "admin/manage_customers";
    }

    @GetMapping("/customers/edit/{id}")
    public String editCustomerForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerService.getCustomerById(id).map(customer -> {
            model.addAttribute("customer", customer);
            return "admin/edit_customer";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "Customer not found.");
            return "redirect:/admin/customers";
        });
    }

    @PostMapping("/customers/update/{id}")
    public String updateCustomer(@PathVariable Long id, @ModelAttribute Customer customer, RedirectAttributes redirectAttributes) {
        try {
            customerService.updateCustomer(id, customer);
            redirectAttributes.addFlashAttribute("successMessage", "Customer updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating customer: " + e.getMessage());
        }
        return "redirect:/admin/customers";
    }

    @PostMapping("/customers/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting customer: " + e.getMessage());
        }
        return "redirect:/admin/customers";
    }
}