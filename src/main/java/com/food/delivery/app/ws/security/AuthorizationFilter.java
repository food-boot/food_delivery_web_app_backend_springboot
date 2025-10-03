package com.food.delivery.app.ws.security;

import io.jsonwebtoken.Jwts;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

/**
 * AuthorizationFilter is a custom Spring Security filter that handles
 * JWT-based authorization for incoming HTTP requests.
 * <p>
 * It extends BasicAuthenticationFilter to perform JWT token validation
 * and set the authenticated user in the Spring Security context.
 */
public class AuthorizationFilter extends BasicAuthenticationFilter {

    /**
     * Constructor to initialize the filter with an AuthenticationManager.
     *
     * @param authManager The AuthenticationManager used by the parent class
     *                    for managing authentication.
     */
    public AuthorizationFilter(AuthenticationManager authManager) {
        super(authManager);
    }

    /**
     * Overrides the default filter behavior to inspect the HTTP Authorization header.
     * <p>
     * - Reads the Authorization header from the request.
     * - Validates the header and JWT token prefix.
     * - Sets the authenticated user in the SecurityContext if token is valid.
     * - Delegates to the next filter in the chain if token is missing or invalid.
     *
     * @param req   The HttpServletRequest object containing the client request
     * @param res   The HttpServletResponse object for the response
     * @param chain The FilterChain to pass the request and response to the next filter
     * @throws IOException      If an input or output exception occurs
     * @throws ServletException If a servlet exception occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String header = req.getHeader(SecurityConstants.HEADER_STRING);

        // If header is missing or does not start with the token prefix, continue the filter chain
        if (header == null || !header.startsWith(SecurityConstants.TOKEN_PREFIX)) {
            chain.doFilter(req, res);
            return;
        }

        // Extract authentication information and set it in the security context
        UsernamePasswordAuthenticationToken authentication = getAuthentication(req);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        chain.doFilter(req, res);
    }

    /**
     * Parses the JWT token from the request and retrieves the authenticated user's details.
     * <p>
     * Steps:
     * - Reads the token from the Authorization header
     * - Removes the token prefix (e.g., "Bearer ")
     * - Parses the token using the signing key
     * - Extracts the username (subject) from the token
     * - Returns a UsernamePasswordAuthenticationToken with the username and empty authorities
     *
     * @param request The HttpServletRequest containing the JWT token
     * @return UsernamePasswordAuthenticationToken if the token is valid, otherwise null
     */
    private UsernamePasswordAuthenticationToken getAuthentication(HttpServletRequest request) {
        String token = request.getHeader(SecurityConstants.HEADER_STRING);

        if (token != null) {
            // Remove token prefix
            token = token.replace(SecurityConstants.TOKEN_PREFIX, "");

            // Parse the token and extract the user (subject)
            String user = Jwts.parser()
                    .setSigningKey(SecurityConstants.TOKEN_SECRET)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();

            // Return authentication object if user is found
            if (user != null) {
                return new UsernamePasswordAuthenticationToken(user, null, new ArrayList<>());
            }
        }

        // Return null if token is invalid or user is not present
        return null;
    }
}
