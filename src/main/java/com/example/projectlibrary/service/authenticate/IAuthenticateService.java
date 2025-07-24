package com.example.projectlibrary.service.authenticate;

import com.example.projectlibrary.model.User;
import com.example.projectlibrary.service.IGenerationService;

import java.util.List;

public interface IAuthenticateService extends IGenerationService<User> {
    long getIdByUsernameAndPassword(String username, String password);
    boolean existsByUsername(String username);
    List<User> findAuthenticateByUsername(String username);
    List<User> findAllByRole();
}
