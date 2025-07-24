package com.example.projectlibrary.repository;

import com.example.projectlibrary.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IAuthenticateRepository extends JpaRepository<User, Long> {
    User findAuthenticateByUsernameAndPassword(String username, String password);
    boolean existsAuthenticateByUsername(String username);
    List<User> findAuthenticatesByUsernameContainingIgnoreCase(String username);
    @Query("SELECT u FROM User u ORDER BY " +
            "CASE u.role WHEN 'admin' THEN 0 WHEN 'user' THEN 1 ELSE 2 END")
    List<User> findAllByRole();
}
