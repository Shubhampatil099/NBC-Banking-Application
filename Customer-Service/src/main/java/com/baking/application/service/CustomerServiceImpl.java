
package com.baking.application.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baking.application.dto.CustomerDTO;
import com.baking.application.entity.Customer;
import com.baking.application.exception.ResourceNotFoundException;
import com.baking.application.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    // Create Customer
    @Override
    public CustomerDTO createCustomer(CustomerDTO customerDTO) {

        if (customerRepository.existsByMobileNumber(customerDTO.getMobileNumber())) {
            throw new IllegalArgumentException("Mobile number already registered");
        }

        if (customerRepository.existsByPanNumber(customerDTO.getPanNumber())) {
            throw new IllegalArgumentException("PAN number already registered");
        }

        Customer customer = modelMapper.map(customerDTO, Customer.class);

        customer.setCustomerStatus(Customer.CustomerStatus.ACTIVE);

        Customer savedCustomer = customerRepository.save(customer);

        return modelMapper.map(savedCustomer, CustomerDTO.class);
    }

    // Get Customer By ID
    @Override
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerById(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId));

        return modelMapper.map(customer, CustomerDTO.class);
    }

    // Get All Customers
    @Override
    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(customer -> modelMapper.map(customer, CustomerDTO.class))
                .toList();
    }

    // Update Customer
    @Override
    public CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO) {

        Customer existingCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId));

        customerRepository.findByMobileNumber(customerDTO.getMobileNumber())
                .filter(customer -> !customer.getCustomerId().equals(customerId))
                .ifPresent(customer -> {
                    throw new IllegalArgumentException("Mobile number already registered");
                });

        customerRepository.findByPanNumber(customerDTO.getPanNumber())
                .filter(customer -> !customer.getCustomerId().equals(customerId))
                .ifPresent(customer -> {
                    throw new IllegalArgumentException("PAN number already registered");
                });

        modelMapper.map(customerDTO, existingCustomer);

        Customer updatedCustomer = customerRepository.save(existingCustomer);

        return modelMapper.map(updatedCustomer, CustomerDTO.class);
    }

    // Delete Customer (Soft Delete)
    @Override
    public void deleteCustomer(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId));

        customer.setCustomerStatus(Customer.CustomerStatus.INACTIVE);

        customerRepository.save(customer);
    }
}
