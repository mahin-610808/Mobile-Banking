package com.bkash.bkash_clone.security;

import com.bkash.bkash_clone.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserDetailsService customUserDetailsService) {
        this.jwtUtil = jwtUtil;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // ✅ OPTIONS রিকোয়েস্ট স্কিপ করুন (CORS preflight)
        if (request.getMethod().equals("OPTIONS")) {
            chain.doFilter(request, response);
            return;
        }

        final String authorizationHeader = request.getHeader("Authorization");
        logger.info("🔍 Authorization Header: {}", authorizationHeader);

        String username = null;
        String jwt = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            logger.info("🔍 JWT Token: {}", jwt.substring(0, Math.min(jwt.length(), 30)) + "...");

            try {
                username = jwtUtil.extractUsername(jwt);
                logger.info("✅ Extracted Username: {}", username);
            } catch (Exception e) {
                logger.error("❌ Error extracting username from JWT: {}", e.getMessage());
            }
        } else {
            logger.warn("⚠️ No Authorization header or not a Bearer token");
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
                logger.info("✅ UserDetails loaded: {}", userDetails.getUsername());

                if (jwtUtil.validateToken(jwt, username)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    logger.info("✅ Authentication successful for user: {}", username);
                } else {
                    logger.warn("❌ Invalid JWT token for user: {}", username);
                }
            } catch (Exception e) {
                logger.error("❌ Error authenticating user: {}", e.getMessage());
            }
        } else {
            logger.info("⏭️ Skipping authentication - username: {}, existing auth: {}",
                    username, SecurityContextHolder.getContext().getAuthentication() != null);
        }

        chain.doFilter(request, response);
    }
}