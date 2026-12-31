package com.hotel.management.Services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hotel.management.Entity.Customer;
import com.hotel.management.Repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer addCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer updateCustomer(Long id, Customer customer) {

        Customer existing = customerRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setCustomerName(customer.getCustomerName());
            existing.setAge(customer.getAge());
            existing.setGender(customer.getGender());
            existing.setMobileNumber(customer.getMobileNumber());
            existing.setEmail(customer.getEmail());

            return customerRepository.save(existing);
        }

        return null;
    }

    public String deleteCustomer(Long id) {

        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
            return "Customer deleted successfully";
        }

        return "Customer not found";
    }
}
