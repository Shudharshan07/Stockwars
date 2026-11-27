package com.github.shudharshan07.stockwars.auth;

import com.github.shudharshan07.stockwars.auth.dto.LoginRequest;
import com.github.shudharshan07.stockwars.auth.dto.LoginResponse;
import com.github.shudharshan07.stockwars.auth.dto.RegisterRequest;
import com.github.shudharshan07.stockwars.auth.dto.RegisterResponse;
import com.github.shudharshan07.stockwars.refresh.RefreshService;
import com.github.shudharshan07.stockwars.refresh.RefreshToken;
import com.github.shudharshan07.stockwars.user.UserService;
import com.github.shudharshan07.stockwars.user.User;
import com.github.shudharshan07.stockwars.user.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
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

    @Autowired
    private RefreshService refreshService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }


    public RegisterResponse register(RegisterRequest request) {

        if(userService.existsUser(request.getUsername())) throw new IllegalArgumentException("Username already exists");

        User user = userService.AddUser(request.getUsername(), encodePassword(request.getPassword()));

        String jwtToken = utils.generateToken(request.getUsername());
        String refreshToken = refreshService.NewToken(user).getToken();

        return new RegisterResponse(request.getUsername(), jwtToken, refreshToken);
    }

    public LoginResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        if(authentication == null || !authentication.isAuthenticated()) {
            throw new BadCredentialsException("Invalid username or password");
        };

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        if(userPrincipal == null) {
            throw new BadCredentialsException("Cant Get User");
        }

        User user = userPrincipal.getUser();

        if(user == null) {
            throw new BadCredentialsException("Cant Get User");
        }

        String jwtToken = utils.generateToken(request.getUsername());
        String refreshToken = refreshService.NewToken(user).getToken();

        return new LoginResponse(request.getUsername(), jwtToken, refreshToken);
    }

    public LoginResponse refreshToken(String token) {
        RefreshToken refreshToken = refreshService.NewToken(token);
        String username = refreshToken.getUser().getUsername();

        String jwtToken = utils.generateToken(username);

        return new LoginResponse(username, jwtToken, refreshToken.getToken());
    }

    public boolean logout(String refreshToken) {
        return refreshService.RemoveToken(refreshToken);
    }
}
