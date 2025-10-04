package com.example.demo.service;

import com.example.demo.model.Customer;
import com.example.demo.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    // GET all
    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    // GET by ID
    public Optional<Customer> getCustomerById(Long id) {
        return repository.findById(id);
    }

    // POST create (ID phải null để Hibernate hiểu là insert mới)
    public Customer createCustomer(Customer customer) {
        customer.setId(null); // đảm bảo Hibernate insert mới
        return repository.save(customer);
    }

    // PUT update (load entity từ DB rồi update, tránh StaleObjectStateException)
    public Optional<Customer> updateCustomer(Long id, Customer customer) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setName(customer.getName());
                    existing.setEmail(customer.getEmail());
                    existing.setPhone(customer.getPhone());
                    // nếu có các field khác thì update thêm ở đây
                    return repository.save(existing);
                });
    }

    // DELETE
    public boolean deleteCustomer(Long id) {
        return repository.findById(id)
                .map(existing -> {
                    repository.delete(existing);
                    return true;
                }).orElse(false);
    }
}
