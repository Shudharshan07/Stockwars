package com.github.shudharshan07.stockwars.refresh;

import com.github.shudharshan07.stockwars.user.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RefreshService {

    @Autowired
    RefreshRepo refreshRepo;

    public RefreshToken NewToken(Users users) {
        RefreshToken token = refreshRepo.findByUser(users).orElse(null);
        if(token == null)
        {
            token = new RefreshToken();
            token.setUser(users);
        }

        token.setToken(UUID.randomUUID().toString());

        return refreshRepo.save(token);
    }

    public RefreshToken NewToken(String refreshToken) {
        RefreshToken token = refreshRepo.findByToken(refreshToken).
                orElseThrow(() -> new BadCredentialsException("Invalid Refresh Token"));

        token.setToken(UUID.randomUUID().toString());

        return refreshRepo.save(token);
    }

    public boolean RemoveToken(String refreshToken) {
        int rows = refreshRepo.deleteByToken(refreshToken);
        return rows != 0;
    }
}
