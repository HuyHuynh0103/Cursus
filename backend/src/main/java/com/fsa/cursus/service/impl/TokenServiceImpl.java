package com.fsa.cursus.service.impl;

import com.fsa.cursus.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class TokenServiceImpl implements TokenService {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    // Prefix constants for better management
    private static final String ACCESS_TOKEN_PREFIX = "access_token:";
    private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";

    @Override
    public boolean saveAccessToken(String token, String username) {
        try {
            redisTemplate.opsForValue().set(ACCESS_TOKEN_PREFIX + token, username, 30, TimeUnit.MINUTES);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public boolean saveRefreshToken(String token, String username) {
        try {
            redisTemplate.opsForValue().set(REFRESH_TOKEN_PREFIX + token, username, 30, TimeUnit.MINUTES);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public boolean deleteTokensByUsername(String username) {
        try {
            // Retrieve all keys from Redis
            Set<String> keys = redisTemplate.keys("*");

            // Filter to find access and refresh tokens associated with this username
            for (String key : keys) {
                String value = redisTemplate.opsForValue().get(key);
                if (username.equals(value)) {
                    // If the username matches, delete the key
                    redisTemplate.delete(key);
                }
            }
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean isAccessTokenValid(String token) {
        return redisTemplate.hasKey(ACCESS_TOKEN_PREFIX + token);
    }

    @Override
    public boolean invalidateAccessToken(String token) {
        try {
            redisTemplate.delete(ACCESS_TOKEN_PREFIX + token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public boolean invalidateRefreshToken(String token) {
        try {
            redisTemplate.delete(REFRESH_TOKEN_PREFIX + token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}