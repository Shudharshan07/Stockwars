package com.github.shudharshan07.stockwars.user;

import com.github.shudharshan07.stockwars.user.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    UserRepo repo;

    public User AddUser(String name, String password)
    {
        User user = new User(name, password);

        repo.save(user);

        return user;
    }

    public boolean existsUser(String username) {
        return repo.existsByUsername(username);
    }

    public UserDetails loadUserByUsername(String username) {
        User user = repo.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Invalid username or password"));

        return new UserPrincipal(user);
    }
}
