package com.hotel.management.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.management.Entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long>{
    Optional<Customer> findFirstByEmailIgnoreCase(String email);
}
