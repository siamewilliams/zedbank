package com.example.banking.repository;

import com.example.banking.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCustomerNumber(String customerNumber);
    Optional<Customer> findByUserUsername(String username);
    boolean existsByNationalId(String nationalId);

    @Query("SELECT c FROM Customer c WHERE " +
           "lower(c.firstName) LIKE lower(concat('%', :q, '%')) OR " +
           "lower(c.lastName) LIKE lower(concat('%', :q, '%')) OR " +
           "lower(c.email) LIKE lower(concat('%', :q, '%')) OR " +
           "lower(c.customerNumber) LIKE lower(concat('%', :q, '%'))")
    Page<Customer> search(@Param("q") String q, Pageable pageable);
}
