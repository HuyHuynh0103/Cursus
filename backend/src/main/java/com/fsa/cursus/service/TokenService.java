package com.fsa.cursus.service;

public interface TokenService {

    // Lưu access token vào Redis
    boolean saveAccessToken(String token, String username);

    // Lưu refresh token vào Redis
    boolean saveRefreshToken(String token, String username);

    // Kiểm tra token có hợp lệ không
    boolean isAccessTokenValid(String token);

    // Xóa access token khỏi Redis
    boolean invalidateAccessToken(String token);

    // Xóa refresh token khỏi Redis
    boolean invalidateRefreshToken(String token);

    boolean deleteTokensByUsername(String username);
}
