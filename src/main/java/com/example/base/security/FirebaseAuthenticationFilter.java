package com.example.base.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.example.base.constant.ResponseStatus;
import com.example.base.dto.UserRolesDto;
import com.example.base.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enhanced Firebase authentication filter that loads user roles for authorization.
 */
@Component
@RequiredArgsConstructor
public class FirebaseAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseAuthenticationFilter.class);
    private final UserRepository userRepository;

    /**
     * Processes each HTTP request to verify Firebase authentication token.
     *
     * @param request     the HTTP request
     * @param response    the HTTP response
     * @param filterChain the filter chain to continue processing
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs during request processing
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = null;

        // 1. Try to get token from Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        // 2. If no token in header, try to get it from cookie named 'idToken'
        if (token == null && request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("idToken".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        if (token != null) {
            logger.info("Verifying Firebase token for request: {}", request.getRequestURI());

            try {
                FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token);
                String firebaseUserId = decodedToken.getUid();
                logger.info("Token successfully verified for user: {}", firebaseUserId);

                UserRolesDto userRoles = userRepository.findUserRolesByFirebaseUserId(firebaseUserId);
                logger.debug("User roles for {}: {}", firebaseUserId, userRoles);

                if (userRoles != null && userRoles.getRoleNames() != null) {
                    // Convert roles to GrantedAuthority with ROLE_ prefix
                    List<GrantedAuthority> authorities = userRoles.getRoleNames().stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                            .collect(Collectors.toList());

                    // For new users with no roles, consider adding a default role
                    if (authorities.isEmpty()) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_USER")); // Default role
                        logger.info("Assigning default role to new user: {}", firebaseUserId);
                    }

                    logger.info("User {} has roles: {}", firebaseUserId,
                            authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()));
                    CustomAuthenticationToken authentication = new CustomAuthenticationToken(
                            firebaseUserId,
                            null,
                            authorities,
                            userRoles.getUserId()
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (FirebaseAuthException e) {
                logger.error("Token verification failed: {}", e.getMessage());
                sendErrorResponse(response, e.getMessage());
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * Sends error response for authentication failures.
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("status", ResponseStatus.ERROR);
        responseBody.put("message", "Invalid token");
        responseBody.put("Error", message);

        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getOutputStream(), responseBody);
    }
}
