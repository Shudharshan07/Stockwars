package com.github.shudharshan07.stockwars.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    UserRepo repo;

    public Users AddUser(String name, String password)
    {
        Users user = new Users(name, password);

        repo.save(user);

        return user;
    }

    public boolean existsUser(String username) {
        return repo.existsByUsername(username);
    }

    public Users loadUserByUsername(String username) {
        return repo.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
    }
}
