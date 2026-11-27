package com.github.shudharshan07.stockwars.redis;

import com.github.shudharshan07.stockwars.wars.Wars;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;


@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, Wars> redisTemplate;

    public Wars getWarByCode(String warCode) {
        return redisTemplate.opsForValue().get(warCode);
    }

    public void putWar(Wars wars) {
        redisTemplate.opsForValue().set(wars.getWarCode(), wars, Duration.ofMinutes(10));
    }

    public void deleteWarByCode(String warCode) {
        redisTemplate.delete(warCode);
    }
}
