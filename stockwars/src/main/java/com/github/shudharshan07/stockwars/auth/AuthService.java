package com.github.shudharshan07.stockwars.auth;

import com.github.shudharshan07.stockwars.auth.dto.LoginRequest;
import com.github.shudharshan07.stockwars.auth.dto.LoginResponse;
import com.github.shudharshan07.stockwars.auth.dto.RegisterRequest;
import com.github.shudharshan07.stockwars.auth.dto.RegisterResponse;
import com.github.shudharshan07.stockwars.user.UserService;
import com.github.shudharshan07.stockwars.user.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils utils;

    @Autowired
    private UserService userService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }


    public RegisterResponse register(RegisterRequest request) {

        if(userService.loadUserByUsername(request.getUsername()) != null) {
            throw new RuntimeException("Username already exists");
        }

        Users user = userService.AddUser(request.getUsername(), encodePassword(request.getPassword()));

        String jwtToken = utils.generateToken(request.getUsername());

        return new RegisterResponse(request.getUsername(), jwtToken, "not now");
    }

    public LoginResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        if(authentication == null || !authentication.isAuthenticated()) return null;


        String jwtToken = utils.generateToken(request.getUsername());
//        Users users = (Users) authentication.getPrincipal();

        // need to add refresh token

//            return ResponseEntity.ok()
//                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
//                    .body(new LoginResponse(request.getUsername(), jwtToken));


        return new LoginResponse(request.getUsername(), jwtToken);
    }

}
