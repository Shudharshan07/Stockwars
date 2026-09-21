package com.github.shudharshan07.stockwars.auth;

import com.github.shudharshan07.stockwars.auth.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    AuthService service;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        LoginResponse response = service.login(request);

        if(response == null) return ResponseEntity.status(401).build();


        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest request) {

        RegisterResponse response = service.register(request);

        if(response == null) return ResponseEntity.status(401).build();


        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh_token")
    public ResponseEntity<LoginResponse> RefreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        LoginResponse response = service.refreshToken(refreshToken);

        if(response == null) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> Logout(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        boolean res = service.logout(refreshToken);

        if(!res) return ResponseEntity.status(401).build();

        return ResponseEntity.status(204).build();
    }

}
