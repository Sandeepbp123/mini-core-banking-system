package com.bankapp.core_banking_system.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.bankapp.core_banking_system.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer,Long> {
    Optional<Customer> findByEmail(String email);
    boolean exisexistsByEmail (String email);
    boolean exisexistsByPhoneNumber (String phoneNumber);

}
