package com.example.projectlibrary.service.authenticate;

import com.example.projectlibrary.model.User;
import com.example.projectlibrary.repository.IAuthenticateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthenticateService implements IAuthenticateService {
    @Autowired
    private IAuthenticateRepository authenticateRepository;

    @Override
    public List<User> findAll() {
        return authenticateRepository.findAll();
    }

    @Override
    public List<User> findAllByRole() {
        return authenticateRepository.findAllByRole();
    }

    @Override
    public User findById(Long id) {
        return authenticateRepository.findById(id).orElse(null);
    }

    @Override
    public void save(User user) {
        authenticateRepository.save(user);
    }

    @Override
    public long getIdByUsernameAndPassword(String username, String password) {
        User user = authenticateRepository.findAuthenticateByUsernameAndPassword(username, password);
        return user != null ? user.getId() : -1;
    }

    @Override
    public boolean existsByUsername(String username) {
        return authenticateRepository.existsAuthenticateByUsername(username);
    }

    @Override
    public List<User> findAuthenticateByUsername(String username) {
        return authenticateRepository.findAuthenticatesByUsernameContainingIgnoreCase(username);
    }
}
