package org.example.service;

import org.example.model.Login;
import org.example.repository.LoginRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    @Autowired
    private LoginRepository loginRepository;


    public Login authenticate(String email, String password) {
        Login login = loginRepository.findByEmail(email);
        if (login != null && login.getPassword().equals(password)) {
            return login;
        }
        return null;
    }
}
