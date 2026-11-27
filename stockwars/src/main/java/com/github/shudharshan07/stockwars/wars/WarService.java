package com.github.shudharshan07.stockwars.wars;

import com.github.shudharshan07.stockwars.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.*;

@Service
public class WarService {

    @Autowired
    private WarRepo repo;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final SecureRandom random = new SecureRandom();

    @Transactional
    public Wars createWar(WarConfig config, User user)
    {
        if (repo.existsByCreatedBy(user)) {
            throw new IllegalStateException("User already has an active war");
        }

        int maxRetries = 10;
        for(int i = 0; i < maxRetries; i++)
        {
            try {
                Wars war = new Wars(config);
                war.setCreatedBy(user);
                war.setWarCode(createWarCode());
                Wars savedWar = repo.save(war);

                return savedWar;
            } catch (DataIntegrityViolationException e) {
                if (i == maxRetries - 1) throw new RuntimeException("Failed to generate unique war code");
            }
        }
        throw new RuntimeException("Unexpected error during war creation");
    }

    public Wars joinWar(String war_code, User user)
    {
        try {
            Wars wars = repo.findByWarCode(war_code).orElse(null);
            if(wars == null) throw new RuntimeException("War not found");

            return wars;
        } catch (Exception e) {
            throw new RuntimeException("Failed to Join the war");
        }
    }

    public String deleteWar(UUID war_id, User user)
    {
        Wars war = repo.findById(war_id)
                .orElseThrow(() -> new RuntimeException("War not found"));

        if (!war.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to delete this war");
        }
        repo.delete(war);
        String warCode = war.getWarCode();
        String metaKey = "war:" + warCode + ":meta";
        String usersKey = "war:" + warCode + ":users";

        redisTemplate.delete(List.of(metaKey, usersKey));
        return warCode;
    }

    private String createWarCode() {
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < 8; i++)
        {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
