package com.hotel.management.Services;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.management.DTO.LoginRequest;
import com.hotel.management.DTO.RegisterRequest;
import com.hotel.management.Entity.Customer;
import com.hotel.management.Entity.User;
import com.hotel.management.Repository.CustomerRepository;
import com.hotel.management.Repository.UserRepository;
import com.hotel.management.Security.JwtService;

import jakarta.persistence.EntityManager;

@Service
public class AuthService {
    private final JwtService jwtService;
    private final EntityManager entityManager;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(JwtService jwtService,
                        EntityManager entityManager,
                        CustomerRepository customerRepository,
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
        this.jwtService = jwtService;
        this.entityManager = entityManager;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Customer Registration
    @Transactional
    public String register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return "Email already registered";
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("CUSTOMER");

        entityManager.persist(user);

        Customer customer = new Customer();

        customer.setCustomerName(request.getName());
        customer.setAge(request.getAge());
        customer.setGender(request.getGender());
        customer.setNumberOfPersons(request.getNumberOfPersons());
        customer.setEmail(request.getEmail());
        customer.setMobileNumber(request.getMobileNumber());
        customer.setUser(user);

        customerRepository.save(customer);

        return "Customer registered successfully";
    }

    // Customer Login
    public String login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return jwtService.generateToken(user.getEmail());
    }
}