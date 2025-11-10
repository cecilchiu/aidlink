
package com.volunbridge.aidlink.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // 1. 產生一個安全的密鑰。在真實應用中，這個密鑰應該來自於設定檔或環境變數。
    private final SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);

    // 2. Token 的有效期限 (毫秒)。這裡是 1 小時。
    private final long validityInMilliseconds = 3600000; // 1h

    /**
     * 根據使用者認證資訊產生 JWT Token
     */
    public String createToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);

        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(secretKey)
                .compact();
    }

    /**
     * 從 Token 中解析出使用者名稱
     */
    public String getUsername(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getSubject();
    }

    /**
     * 驗證 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            // Token 解析失敗 (例如：過期、簽名錯誤等)
            return false;
        }
    }
}
