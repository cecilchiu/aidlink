
package com.volunbridge.aidlink.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserDetailsService userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            // 1. 從請求中解析出 JWT Token
            String jwt = resolveToken(request);

            // 2. 驗證 Token 是否存在且有效
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                // 3. 如果有效，就讀取使用者名稱
                String username = tokenProvider.getUsername(jwt);
                // 4. 根據使用者名稱，從資料庫讀取使用者詳細資訊
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                // 5. 建立一個代表「已認證」狀態的 Authentication 物件
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                // 6. 將這個物件設定到 Spring Security 的安全上下文中
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            // 如果在過程中發生任何異常，確保安全上下文是乾淨的
            SecurityContextHolder.clearContext();
            logger.error("Could not set user authentication in security context", ex);
        }

        // 7. 讓請求繼續往下走
        filterChain.doFilter(request, response);
    }

    /**
     * 從 HTTP 請求的 Authorization 標頭中解析出 Token
     * @param request a {@link HttpServletRequest} object.
     * @return a {@link String} object.
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // 回傳 "Bearer " 後面的部分
            return bearerToken.substring(7);
        }
        return null;
    }
}
